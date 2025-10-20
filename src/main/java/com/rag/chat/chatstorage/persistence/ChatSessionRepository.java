package com.rag.chat.chatstorage.persistence;

import com.rag.chat.chatstorage.domain.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChatSessionRepository extends JpaRepository<ChatSession, UUID> {

    Page<ChatSession> findByUserIdAndDeletedFalse(String userId, Pageable pageable);
}
