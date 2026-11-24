CREATE TABLE ai_conversation_contexts (
    conversation_id UUID PRIMARY KEY,
    patient_id UUID NOT NULL
);

CREATE TABLE ai_chat_requests (
    request_id UUID PRIMARY KEY,
    conversation_id UUID NOT NULL,
    actor_id UUID NOT NULL,
    user_message_id UUID NOT NULL,
    response_message_id UUID UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'FAILED', 'CANCELLED'))
);

CREATE INDEX idx_ai_chat_requests_active ON ai_chat_requests (conversation_id, status, expires_at);
