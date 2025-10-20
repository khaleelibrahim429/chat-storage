package com.rag.chat.chatstorage.application;

import com.rag.chat.chatstorage.domain.*;
import com.rag.chat.chatstorage.persistence.ChatMessageRepository;
import com.rag.chat.chatstorage.persistence.ChatSessionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class ChatService {

    private final ChatSessionRepository sessionRepo;
    private final ChatMessageRepository messageRepo;

    public ChatService(ChatSessionRepository sessionRepo, ChatMessageRepository messageRepo) {
        this.sessionRepo = sessionRepo;
        this.messageRepo = messageRepo;
    }

    //create session
    public ChatSession createSession(String userId, String title) {
        ChatSession session = ChatSession.builder()
                .userId(userId)
                .title(title)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return sessionRepo.save(session);
    }

    public Page<ChatSession> listSessions(String userId, Pageable pageable) {
        return sessionRepo.findByUserIdAndDeletedFalse(userId, pageable);
    }

    public void renameSession(UUID sessionId, String newTitle) {
        ChatSession session = getSessionOrThrow(sessionId);
        session.setTitle(newTitle);
        session.setUpdatedAt(Instant.now());
    }

    public void toggleFavorite(UUID sessionId, boolean favorite) {
        ChatSession session = getSessionOrThrow(sessionId);
        session.setFavorite(favorite);
        session.setUpdatedAt(Instant.now());
    }

    public void deleteSession(UUID sessionId, boolean hardDeleteMessages) {
        ChatSession session = getSessionOrThrow(sessionId);
        session.setDeleted(true);
        session.setUpdatedAt(Instant.now());
        if (hardDeleteMessages) {
            messageRepo.deleteBySession(session);
        }
    }


    public ChatMessage addMessage(UUID sessionId, Sender sender, String content, String contextJson, String metadataJson) {
        ChatSession session = getSessionOrThrow(sessionId);
        ChatMessage message = ChatMessage.builder()
                .session(session)
                .sender(sender)
                .content(content)
                .contextJson(contextJson)
                .metadataJson(metadataJson)
                .createdAt(Instant.now())
                .build();
        return messageRepo.save(message);
    }

    public Page<ChatMessage> getMessages(UUID sessionId, Pageable pageable) {
        ChatSession session = getSessionOrThrow(sessionId);
        return messageRepo.findBySessionOrderByCreatedAtAsc(session, pageable);
    }

    private ChatSession getSessionOrThrow(UUID id) {
        return sessionRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + id));
    }
}
