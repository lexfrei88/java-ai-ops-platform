#!/usr/bin/env bash
# Seeds DLQ incident: queues, read-only user, 15 poison msgs, synthetic alert.
set -euo pipefail
API=http://localhost:15672/api; AUTH=admin:admin_dev_only; V=%2F
j() { curl -fsS -u "$AUTH" -H 'content-type: application/json' "$@"; }
READER_PASS=${RABBIT_READONLY_PASS:-reader_dev_only}

j -X PUT "$API/queues/$V/catalog.updates.dlq" -d '{"durable":true}'
j -X PUT "$API/queues/$V/catalog.updates.queue" \
  -d '{"durable":true,"arguments":{"x-dead-letter-exchange":"","x-dead-letter-routing-key":"catalog.updates.dlq"}}'

# "monitoring" tag lists queue stats via HTTP API with ZERO vhost perms. Do NOT grant read: it allows queue purge (verified).
j -X PUT "$API/users/mcp_reader" -d "{\"password\":\"$READER_PASS\",\"tags\":\"monitoring\"}"
j -X PUT "$API/permissions/$V/mcp_reader" -d '{"configure":"","write":"","read":""}'

# publish 15 malformed payloads straight into the DLQ (default exchange routes by queue name)
for i in $(seq 1 15); do
  j -X POST "$API/exchanges/$V/amq.default/publish" \
    -d "{\"properties\":{},\"routing_key\":\"catalog.updates.dlq\",\"payload\":\"{\\\"sku\\\": \\\"BAD-$i\\\", \\\"price\\\": \",\"payload_encoding\":\"string\"}" >/dev/null
done

curl -fsS -X POST http://localhost:9093/api/v2/alerts -H 'content-type: application/json' -d '[{
  "labels":{"alertname":"DlqMessagesHigh","service":"catalog-service","severity":"critical"},
  "annotations":{"summary":"catalog.updates.dlq has 15 messages","runbook_uri":"runbooks://DlqMessagesHigh"}}]'
echo; echo "seeded"
