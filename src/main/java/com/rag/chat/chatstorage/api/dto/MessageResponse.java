package com.rag.chat.chatstorage.api.dto;

import com.rag.chat.chatstorage.domain.Sender;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        UUID sessionId,
        Sender sender,
        String content,
        Map<String, Object> context,
        Map<String, Object> metadata,
        Instant createdAt
) {
}
