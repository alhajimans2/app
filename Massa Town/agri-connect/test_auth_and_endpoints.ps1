# Test Authentication and Data Retrieval Endpoints
$baseUrl = "http://localhost:8080/api"
$timestamp = [int][double]::Parse((Get-Date -UFormat %s))
$uniquePhone = "+2321$($timestamp.ToString().Substring(0,7))" # e.g., +2321XXXXXXX
$uniqueEmail = "test.buyer+$timestamp@example.com"
$password = "TestPass123!" # must meet policy
$ErrorActionPreference = "Stop"

Write-Host "`n=== AGRI-CONNECT API TESTING ===`n" -ForegroundColor Cyan

# 1. Register a test user
Write-Host "[1/5] Testing User Registration..." -ForegroundColor Yellow
$registered = $false
$registerBody = @{
    phoneNumber = $uniquePhone
    email = $uniqueEmail
    firstName = "Test"
    lastName = "Buyer"
    password = $password
    confirmPassword = $password
    userType = "BUYER"
    location = "Freetown"
    bio = "Test buyer account"
} | ConvertTo-Json

try {
    $registerResponse = Invoke-WebRequest -Uri "$baseUrl/auth/register" -Method POST -ContentType "application/json" -Body $registerBody
    Write-Host "  [OK] User registered successfully (Status: $($registerResponse.StatusCode))" -ForegroundColor Green
    $registerData = $registerResponse.Content | ConvertFrom-Json
    Write-Host "  User ID: $($registerData.user.id)" -ForegroundColor Gray
    Write-Host "  Token received: $($registerData.token.Substring(0, 20))..." -ForegroundColor Gray
    $token = $registerData.token
    $registered = $true
} catch {
    $status = $null
    if ($_.Exception.Response) { $status = $_.Exception.Response.StatusCode }
    $errBody = $null
    try { if ($_.Exception.Response) { $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream()); $errBody = $reader.ReadToEnd() } } catch {}
    if ($errBody) { Write-Host "  [DETAIL] $errBody" -ForegroundColor DarkYellow }
    switch ($status) {
        409 { Write-Host "  [INFO] User already exists, proceeding to login..." -ForegroundColor Yellow; $token = $null }
        400 { Write-Host "  [INFO] Registration validation failed (400). Will attempt login with known credentials..." -ForegroundColor Yellow; $token = $null }
        default { Write-Host "  [ERROR] Registration failed: $($_.Exception.Message)" -ForegroundColor Red; $token = $null }
    }
}

# 2. Login to get JWT token (if registration didn't provide one)
if (-not $token) {
    Write-Host "`n[2/5] Testing User Login..." -ForegroundColor Yellow
    # Try dynamic phone first, then fallback to email
    $loginAttempts = @(
        @{ loginIdentifier = $uniquePhone; password = $password },
        @{ loginIdentifier = "test.buyer@example.com"; password = $password }
    )
    $loginSucceeded = $false
    foreach ($attempt in $loginAttempts) {
        $loginBody = $attempt | ConvertTo-Json

    try {
        $loginResponse = Invoke-WebRequest -Uri "$baseUrl/auth/login" -Method POST -ContentType "application/json" -Body $loginBody
        Write-Host "  [OK] Login successful (Status: $($loginResponse.StatusCode))" -ForegroundColor Green
        $loginData = $loginResponse.Content | ConvertFrom-Json
        $token = $loginData.token
        Write-Host "  Token: $($token.Substring(0, 20))..." -ForegroundColor Gray
        Write-Host "  User: $($loginData.user.firstName) $($loginData.user.lastName)" -ForegroundColor Gray
        $loginSucceeded = $true
        break
    } catch {
        $status = $null; if ($_.Exception.Response) { $status = $_.Exception.Response.StatusCode }
        $errBody = $null; try { if ($_.Exception.Response) { $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream()); $errBody = $reader.ReadToEnd() } } catch {}
        Write-Host "  [WARN] Login attempt failed ($status): $($_.Exception.Message)" -ForegroundColor Yellow
        if ($errBody) { Write-Host "  [DETAIL] $errBody" -ForegroundColor DarkYellow }
    }
    }
    if (-not $loginSucceeded) {
        Write-Host "  [ERROR] All login attempts failed. Please ensure a seeded user exists or registration succeeds." -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "`n[2/5] Login skipped (token obtained from registration)" -ForegroundColor Yellow
}

# 3. Validate JWT token
Write-Host "`n[3/5] Validating JWT Token..." -ForegroundColor Yellow
try {
    $headers = @{ "Authorization" = "Bearer $token" }
    $validateResponse = Invoke-WebRequest -Uri "$baseUrl/auth/validate" -Method GET -Headers $headers
    Write-Host "  [OK] Token is valid (Status: $($validateResponse.StatusCode))" -ForegroundColor Green
    $userData = $validateResponse.Content | ConvertFrom-Json
    Write-Host "  Authenticated as: $($userData.firstName) $($userData.lastName) ($($userData.userType))" -ForegroundColor Gray
} catch {
    Write-Host "  [ERROR] Token validation failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# 4. Test Products Endpoint
Write-Host "`n[4/5] Testing Products Endpoint..." -ForegroundColor Yellow
try {
    $productsResponse = Invoke-WebRequest -Uri "$baseUrl/products" -Method GET -Headers $headers
    Write-Host "  [OK] Products retrieved (Status: $($productsResponse.StatusCode))" -ForegroundColor Green
    $products = $productsResponse.Content | ConvertFrom-Json
    Write-Host "  Total products: $($products.Count)" -ForegroundColor Gray
    if ($products.Count -gt 0) {
        $sample = $products[0]
        Write-Host "  Sample product: $($sample.name) - $($sample.price) $($sample.unit)" -ForegroundColor Gray
    } else {
        Write-Host "  [WARNING] No products found in database" -ForegroundColor Yellow
        Write-Host "  -> Creating a sample product..." -ForegroundColor Yellow
        $sampleProduct = @{
            name = "Test Cassava"
            description = "Fresh cassava for sale"
            category = "ROOTS"
            price = 25.50
            unit = "kg"
            quantity = 100
            minimumOrder = 5
            available = $true
            farmerId = $userData.id
        } | ConvertTo-Json
        try {
            $createResp = Invoke-WebRequest -Uri "$baseUrl/products" -Method POST -Headers $headers -ContentType "application/json" -Body $sampleProduct
            Write-Host "  [OK] Sample product created (Status: $($createResp.StatusCode))" -ForegroundColor Green
        } catch {
            $status = $null; if ($_.Exception.Response) { $status = $_.Exception.Response.StatusCode }
            Write-Host "  [WARN] Failed to create sample product ($status): $($_.Exception.Message)" -ForegroundColor Yellow
        }
        # Re-fetch products
        try {
            $productsResponse = Invoke-WebRequest -Uri "$baseUrl/products" -Method GET -Headers $headers
            $products = $productsResponse.Content | ConvertFrom-Json
            Write-Host "  Total products after insert: $($products.Count)" -ForegroundColor Gray
            if ($products.Count -gt 0) {
                $sample = $products[0]
                Write-Host "  Sample product: $($sample.name) - $($sample.price) $($sample.unit)" -ForegroundColor Gray
            }
        } catch {}
    }
} catch {
    Write-Host "  [ERROR] Products endpoint failed: $($_.Exception.Message)" -ForegroundColor Red
}

# 5. Test Dashboard Stats Endpoint
Write-Host "`n[5/5] Testing Dashboard Stats Endpoint..." -ForegroundColor Yellow
try {
    $statsResponse = Invoke-WebRequest -Uri "$baseUrl/dashboard/stats" -Method GET -Headers $headers
    Write-Host "  [OK] Dashboard stats retrieved (Status: $($statsResponse.StatusCode))" -ForegroundColor Green
    $stats = $statsResponse.Content | ConvertFrom-Json
    Write-Host "  Total Users: $($stats.totalUsers)" -ForegroundColor Gray
    Write-Host "  Total Products: $($stats.totalProducts)" -ForegroundColor Gray
    Write-Host "  Total Orders: $($stats.totalOrders)" -ForegroundColor Gray
    Write-Host "  Active Users: $($stats.activeUsers)" -ForegroundColor Gray
} catch {
    Write-Host "  [ERROR] Dashboard stats endpoint failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Summary
Write-Host "`n=== TEST SUMMARY ===`n" -ForegroundColor Cyan
if ($registered) { Write-Host "[PASS] Registration succeeded" -ForegroundColor Green } else { Write-Host "[INFO] Registration skipped or failed; used login" -ForegroundColor Yellow }
Write-Host "[PASS] Backend authentication is working correctly" -ForegroundColor Green
Write-Host "[PASS] JWT token generation and validation successful" -ForegroundColor Green
Write-Host "[INFO] Data retrieval endpoints tested" -ForegroundColor Green
Write-Host "`nAuthentication flow verified successfully!`n" -ForegroundColor Green
