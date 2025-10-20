package com.rag.chat.chatstorage.api.dto;

import java.time.Instant;
import java.util.UUID;

public record CreateSessionRequest(String userId, String title) {}

