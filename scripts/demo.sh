#!/usr/bin/env bash
set -euo pipefail

BASE_ORDERS="${ORDERS_URL:-http://localhost:8083}"
BASE_NOTIFICATIONS="${NOTIFICATIONS_URL:-http://localhost:8084}"

printf '\n== Seeded catalog ==\n'
curl --fail --silent --show-error http://localhost:8081/api/products

printf '\n\n== Create an order ==\n'
ORDER_RESPONSE=$(curl --fail --silent --show-error \
  -H 'Content-Type: application/json' \
  -d '{
    "customerEmail": "demo@example.com",
    "items": [
      {"sku": "KB-1001", "quantity": 1},
      {"sku": "MS-2001", "quantity": 2}
    ]
  }' \
  "${BASE_ORDERS}/api/orders")
printf '%s\n' "$ORDER_RESPONSE"

ORDER_ID=$(printf '%s' "$ORDER_RESPONSE" | python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])')

printf '\n== Wait for Kafka consumer / notification record ==\n'
NOTIFICATION_RESPONSE='[]'
for attempt in $(seq 1 20); do
  NOTIFICATION_RESPONSE=$(curl --fail --silent --show-error \
    "${BASE_NOTIFICATIONS}/api/notifications?orderId=${ORDER_ID}")
  if [[ "$(printf '%s' "$NOTIFICATION_RESPONSE" | python3 -c 'import json,sys; print(len(json.load(sys.stdin)))')" -gt 0 ]]; then
    break
  fi
  sleep 1
done
if [[ "$NOTIFICATION_RESPONSE" == '[]' ]]; then
  echo "No notification record appeared for order ${ORDER_ID}. Check notification-service and Kafka logs." >&2
  exit 1
fi
printf '%s\n' "$NOTIFICATION_RESPONSE"

printf '\n== Inventory after reservation ==\n'
curl --fail --silent --show-error http://localhost:8082/api/inventory
printf '\n'
