package com.rag.chat.chatstorage.persistence;

import com.rag.chat.chatstorage.domain.ChatMessage;
import com.rag.chat.chatstorage.domain.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    // Fetch messages for a session, ordered by creation time
    Page<ChatMessage> findBySessionOrderByCreatedAtAsc(ChatSession session, Pageable pageable);

    // Delete all messages belonging to a session
    void deleteBySession(ChatSession session);
}
