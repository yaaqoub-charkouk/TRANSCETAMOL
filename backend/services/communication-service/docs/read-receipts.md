# Real-time message read receipts

After authenticating STOMP, subscribe to `/user/queue/read-receipts`.
This is a private user destination: do not append a user ID.

When a conversation is visible, call the existing endpoint with the reader's JWT:

```http
PUT /api/chat/conversations/{conversationId}/read
Content-Type: application/json
Authorization: Bearer <reader token>
```

```json
{"throughMessageId":"last-visible-message-uuid"}
```

The optional marker must belong to this conversation. Without a body, incoming
unread messages up to the operation's cutoff are marked read. The HTTP response
remains `{ "updatedMessages": 2, "readAt": "..." }`.

After the transaction commits, both participants receive:

```json
{
  "conversationId": "conversation-uuid",
  "readerId": "doctor-user-uuid",
  "messageIds": ["message-uuid-1", "message-uuid-2"],
  "readAt": "2026-12-12T10:00:00Z"
}
```

Example frontend handler (using an already connected STOMP client):

```javascript
client.subscribe('/user/queue/read-receipts', frame => {
  const receipt = JSON.parse(frame.body);
  // Find this conversation in local state. For each matching message ID,
  // set readAt to receipt.readAt. Render outgoing messages as Read.
  updateMessagesRead(receipt.conversationId, receipt.messageIds, receipt.readAt);
});
```

`updateMessagesRead` represents your frontend state update, not a backend method.
Only the IDs in the event changed: do not mark every message in the conversation.
The reader's own sessions also receive the event to synchronize their inbox.
No event is emitted if nothing changed or the transaction rolls back.
Both patient-to-doctor and doctor-to-patient reads use this same flow.

On reconnect, reload history and conversation unread counts through REST;
WebSocket events are live updates and are not replayed. If your conversation list
shows an unread badge, refresh its count when receiving a receipt for the current
user, or calculate it from complete local state. Do not treat message delivery
alone as proof the user read it.
