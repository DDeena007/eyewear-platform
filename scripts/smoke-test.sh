#!/usr/bin/env bash
set -euo pipefail

GATEWAY="${GATEWAY:-http://localhost:8080}"
pass() { echo "  [pass] $1"; }
fail() { echo "  [FAIL] $1"; exit 1; }

order_status() {
    local id=$1
    for _ in $(seq 1 20); do
        status=$(curl -sf "$GATEWAY/api/orders/$id" | sed -E 's/.*"status":"([A-Z]+)".*/\1/')
        [ "$status" != "PENDING" ] && { echo "$status"; return; }
        sleep 1
    done
    echo "PENDING"
}

place() {
    curl -sf -X POST "$GATEWAY/api/orders" -H 'Content-Type: application/json' -d "$1" \
        | sed -E 's/.*"id":"([^"]+)".*/\1/'
}

echo "==> Smoke test against $GATEWAY"

curl -sf "$GATEWAY/api/catalog/products" | grep -q EYE-AVI-001 && pass "catalog lists products" || fail "catalog"
curl -sf "$GATEWAY/api/inventory/EYE-AVI-001" | grep -q '"available"' && pass "inventory returns stock" || fail "inventory"

before=$(curl -sf "$GATEWAY/api/inventory/EYE-WAY-003" | sed -E 's/.*"available":([0-9]+).*/\1/')
id=$(place '{"customerName":"Smoke Test","sku":"EYE-WAY-003","quantity":2}')
[ "$(order_status "$id")" = "CONFIRMED" ] && pass "in-stock order confirmed via Kafka" || fail "order $id not confirmed"
after=$(curl -sf "$GATEWAY/api/inventory/EYE-WAY-003" | sed -E 's/.*"available":([0-9]+).*/\1/')
[ $((before - after)) -eq 2 ] && pass "stock reduced by 2 ($before -> $after)" || fail "stock not reduced"

id=$(place '{"customerName":"Smoke Test","sku":"EYE-RCT-005","quantity":10}')
[ "$(order_status "$id")" = "REJECTED" ] || {
    curl -sf -X POST "$GATEWAY/api/inventory/EYE-RCT-005/restock" -H 'Content-Type: application/json' -d '{"quantity":1}' >/dev/null
    fail "out-of-stock order not rejected"
}
pass "out-of-stock order rejected"

code=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$GATEWAY/api/orders" -H 'Content-Type: application/json' \
    -d '{"customerName":"Smoke Test","sku":"NOPE-000","quantity":1}')
[ "$code" = "422" ] && pass "unknown SKU returns 422" || fail "unknown SKU returned $code"

code=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$GATEWAY/api/orders" -H 'Content-Type: application/json' \
    -d '{"customerName":"","sku":"EYE-AVI-001","quantity":0}')
[ "$code" = "400" ] && pass "invalid request returns 400" || fail "validation returned $code"

curl -sf "$GATEWAY/" | grep -q "Eyewear Order" && pass "UI served by gateway" || fail "UI"

echo "All smoke tests passed."
