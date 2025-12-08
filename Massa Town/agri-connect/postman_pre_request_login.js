// Postman Pre-request Script: Auto-login to fetch JWT and set {{token}}
// Requires env vars: baseUrl, loginIdentifier, password

if (!pm.environment.get("token")) {
  const baseUrl = pm.environment.get("baseUrl") || "http://localhost:8080/api";
  const loginIdentifier = pm.environment.get("loginIdentifier") || "test.buyer@example.com";
  const password = pm.environment.get("password") || "TestPass123!";

  pm.sendRequest({
    url: baseUrl + "/auth/login",
    method: "POST",
    header: { "Content-Type": "application/json" },
    body: { mode: "raw", raw: JSON.stringify({ loginIdentifier, password }) }
  }, (err, res) => {
    if (err) {
      console.log("Login error:", err);
      return;
    }
    if (res && res.code === 200) {
      try {
        const json = res.json();
        if (json && json.token) {
          pm.environment.set("token", json.token);
          console.log("Token set in environment");
        }
      } catch (e) {
        console.log("Failed to parse login response:", e);
      }
    } else {
      console.log("Login failed with status:", res && res.code);
    }
  });
}
