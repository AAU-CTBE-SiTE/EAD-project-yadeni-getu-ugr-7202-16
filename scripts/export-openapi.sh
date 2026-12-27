#!/usr/bin/env bash
# Saves each service's OpenAPI document (through the gateway) into docs/openapi/.
# The whole system must be running.
set -e
mkdir -p docs/openapi
for entry in auth:auth-user-service menu:menu-inventory-service orders:order-service ai:ai-service; do
  path="${entry%%:*}"; name="${entry##*:}"
  curl -sf "http://localhost:8080/docs/$path/v3/api-docs" -o "docs/openapi/$name.json"
  echo "saved docs/openapi/$name.json"
done
