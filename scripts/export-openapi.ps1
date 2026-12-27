# Saves each service's OpenAPI document (through the gateway) into docs/openapi/.
# The whole system must be running.
New-Item -ItemType Directory -Force -Path docs/openapi | Out-Null
$docs = @{ "auth" = "auth-user-service"; "menu" = "menu-inventory-service"; "orders" = "order-service"; "ai" = "ai-service" }
foreach ($path in $docs.Keys) {
    $name = $docs[$path]
    Invoke-WebRequest -UseBasicParsing "http://localhost:8080/docs/$path/v3/api-docs" -OutFile "docs/openapi/$name.json"
    Write-Host "saved docs/openapi/$name.json"
}
