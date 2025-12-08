$json = @{
    phoneNumber = '+15551230001'
    email = 'test.buyer@example.com'
    firstName = 'Test'
    lastName = 'Buyer'
    password = 'TestPass123'
    confirmPassword = 'TestPass123'
    userType = 'BUYER'
    location = 'Freetown'
    bio = 'Test buyer'
} | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri 'http://localhost:8080/api/auth/register' -Method POST -ContentType 'application/json' -Body $json -ErrorAction Stop
    Write-Host "[SUCCESS] Registration successful - Status: $($response.StatusCode)"
    Write-Host "Response:"
    $response.Content
} catch {
    Write-Host "[ERROR] Registration failed: $($_.Exception.Message)"
}
