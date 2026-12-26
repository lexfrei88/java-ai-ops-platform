# Spec 003: Read-only Ops MCP Server
Tools: getQueueHealth(enum queue), getFiringAlerts(severity enum). Resource: runbooks://{alertName}.
Bearer auth on /mcp/** (constant-time compare); 401 otherwise. One JSON audit line per tool call.
Upstream creds: RabbitMQ `mcp_reader` (monitoring tag, zero vhost perms — `read` perm allows purge). No write tools.
