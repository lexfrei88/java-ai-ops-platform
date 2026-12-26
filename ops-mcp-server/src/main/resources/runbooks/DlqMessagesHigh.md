# DlqMessagesHigh
1. Check `getQueueHealth` for the affected queue; confirm DLQ count rising.
2. Inspect a sample message in RabbitMQ UI (do not purge before saving samples).
3. Poison JSON -> fix producer; schema mismatch -> check last deploy; then replay.
