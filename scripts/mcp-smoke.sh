#!/usr/bin/env bash
# Smoke test: needs ops-mcp-server on :8080 and MCP_SERVER_TOKEN set.
set -u
u=http://localhost:8080/mcp
SID=""
call() { curl -s -X POST $u ${SID:+-H "Mcp-Session-Id: $SID"} -H 'Content-Type: application/json' -H 'Accept: application/json, text/event-stream' -H "Authorization: Bearer ${MCP_SERVER_TOKEN}" -d "$1"; echo; }
echo "noauth: $(curl -s -o /dev/null -w %{http_code} -X POST $u -H 'Content-Type: application/json' -d '{}')"
SID=$(curl -s -D - -o /dev/null -X POST $u -H 'Content-Type: application/json' -H 'Accept: application/json, text/event-stream' -H "Authorization: Bearer ${MCP_SERVER_TOKEN}" -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"smoke","version":"1"}}}' | tr -d '\r' | awk -F': ' 'tolower($1)=="mcp-session-id"{print $2}')
echo "session: ${SID:-NONE}"
call '{"jsonrpc":"2.0","method":"notifications/initialized"}' >/dev/null
call '{"jsonrpc":"2.0","id":2,"method":"tools/list"}' | head -c 400; echo
call '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"getQueueHealth","arguments":{"queue":"CATALOG_UPDATES"}}}' | head -c 500; echo
call '{"jsonrpc":"2.0","id":4,"method":"tools/call","params":{"name":"getFiringAlerts","arguments":{"severity":"ALL"}}}' | head -c 500; echo
