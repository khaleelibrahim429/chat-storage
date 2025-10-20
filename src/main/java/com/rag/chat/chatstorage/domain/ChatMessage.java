package com.rag.chat.chatstorage.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private ChatSession session;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Sender sender;

    @Column(columnDefinition = "text", nullable = false)
    private String content;

    @Column(columnDefinition = "jsonb")
    private String contextJson;

    @Column(columnDefinition = "jsonb")
    private String metadataJson;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
