package com.rag.chat.chatstorage.api.dto;

import java.time.Instant;
import java.util.UUID;

public record SessionResponse(
        UUID id,
        String userId,
        String title,
        boolean favorite,
        boolean deleted,
        Instant createdAt,
        Instant updatedAt
) {
}
