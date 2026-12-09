# Manual API Testing with curl

Use these requests to create seller orders and buyer questions, then refresh the Seller and Ops dashboards. The examples assume the backend is available at `http://localhost:8080`.

## One-time setup

Create a Seller1 bearer token for protected order requests:

```bash
export API_URL=http://localhost:8080
export SELLER_TOKEN=$(curl -sS -X POST "$API_URL/api/auth/token" \
  -H 'Content-Type: application/json' \
  -d '{"username":"Seller1","password":"Colombia123"}' \
  | python3 -c 'import json, sys; print(json.load(sys.stdin)["accessToken"])')
```

The seed orders owned by `Seller1` are `1001`, `1002`, and `1003`. The order-creation examples below return a new `id`; use it with the public buyer-question examples.

## Buyer question controller: five requests

These calls are public and intentionally do not send a bearer token. Priorities are inferred from the question body.

### 1. Normal question for a seed order

```bash
curl -i -X POST "$API_URL/api/orders/1001/questions" \
  -H 'Content-Type: application/json' \
  -d '{"productId":2,"body":"Could you confirm the keyboard dispatch date?"}'
```

### 2. High-priority address issue

```bash
curl -i -X POST "$API_URL/api/orders/1002/questions" \
  -H 'Content-Type: application/json' \
  -d '{"productId":1,"body":"Urgent: I need to correct my delivery address today."}'
```

### 3. Critical delivery issue

```bash
curl -i -X POST "$API_URL/api/orders/1003/questions" \
  -H 'Content-Type: application/json' \
  -d '{"body":"Critical: my delivery has not arrived and I need immediate help."}'
```

### 4. Normal product question without a product reference

```bash
curl -i -X POST "$API_URL/api/orders/1001/questions" \
  -H 'Content-Type: application/json' \
  -d '{"body":"Can you share the expected delivery window?"}'
```

### 5. Question for a newly created order

Replace `NEW_ORDER_ID` with the `id` returned by one of the create-order requests.

```bash
curl -i -X POST "$API_URL/api/orders/NEW_ORDER_ID/questions" \
  -H 'Content-Type: application/json' \
  -d '{"body":"Urgent: please confirm the shipping status for this new order."}'
```

## Seller order controller: five listing requests

These calls require `SELLER_TOKEN`. Seller tokens only return orders owned by that seller.

### 1. List all Seller1 orders

```bash
curl -i "$API_URL/api/seller/orders" \
  -H "Authorization: Bearer $SELLER_TOKEN"
```

### 2. Filter by accepted status

```bash
curl -i "$API_URL/api/seller/orders?status=ACCEPTED" \
  -H "Authorization: Bearer $SELLER_TOKEN"
```

### 3. Filter by preparation status

```bash
curl -i "$API_URL/api/seller/orders?status=IN_PREPARATION" \
  -H "Authorization: Bearer $SELLER_TOKEN"
```

### 4. Filter by buyer ID

```bash
curl -i "$API_URL/api/seller/orders?buyerId=buyer-101" \
  -H "Authorization: Bearer $SELLER_TOKEN"
```

### 5. Filter by the current UTC date

```bash
curl -i "$API_URL/api/seller/orders?createdOn=$(date -u +%F)" \
  -H "Authorization: Bearer $SELLER_TOKEN"
```

## Seller order controller: five creation requests

All created orders are automatically assigned to the seller encoded in `SELLER_TOKEN`. `totalValue` must be greater than zero. Copy the returned `id` to create a buyer question for that order.

### 1. Accepted electronics order

```bash
curl -i -X POST "$API_URL/api/seller/orders" \
  -H "Authorization: Bearer $SELLER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"buyerId":"buyer-demo-001","buyerAddress":"10 Market Street, Austin, TX","status":"ACCEPTED","totalValue":129.99}'
```

### 2. In-preparation order

```bash
curl -i -X POST "$API_URL/api/seller/orders" \
  -H "Authorization: Bearer $SELLER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"buyerId":"buyer-demo-002","buyerAddress":"20 River Road, Denver, CO","status":"IN_PREPARATION","totalValue":74.50}'
```

### 3. Shipped order

```bash
curl -i -X POST "$API_URL/api/seller/orders" \
  -H "Authorization: Bearer $SELLER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"buyerId":"buyer-demo-003","buyerAddress":"30 Pine Avenue, Seattle, WA","status":"SHIPPED","totalValue":249.00}'
```

### 4. Delivered order

```bash
curl -i -X POST "$API_URL/api/seller/orders" \
  -H "Authorization: Bearer $SELLER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"buyerId":"buyer-demo-004","buyerAddress":"40 Ocean Drive, Miami, FL","status":"DELIVERED","totalValue":39.95}'
```

### 5. High-value accepted order

```bash
curl -i -X POST "$API_URL/api/seller/orders" \
  -H "Authorization: Bearer $SELLER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"buyerId":"buyer-demo-005","buyerAddress":"50 Lake Boulevard, Boston, MA","status":"ACCEPTED","totalValue":599.99}'
```

## Dashboard verification

1. Sign in as `Seller1` and open `/seller`. Newly created orders update seller revenue and order-status metrics after a dashboard reload. New buyer questions appear in the seller question queue and unresolved-question metric.
2. Sign in as `OpsLeadershipAdmin` and open `/ops`. Open buyer questions appear in the cross-store queue and can change the seller health charts when classified as high priority or critical.
3. To test a question-state change, use the Seller dashboard selector or call `PATCH /api/questions/{questionId}/state` with the Seller1 bearer token.
