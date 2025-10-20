package com.rag.chat.chatstorage.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rag.chat.chatstorage.api.dto.*;
import com.rag.chat.chatstorage.application.ChatService;
import com.rag.chat.chatstorage.domain.ChatMessage;
import com.rag.chat.chatstorage.domain.ChatSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions")
public class ChatController {

    private final ChatService chatService;
    private final ObjectMapper mapper = new ObjectMapper();

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // --- Session APIs ---

    @PostMapping
    public SessionResponse createSession(@RequestBody CreateSessionRequest req) {
        ChatSession s = chatService.createSession(req.userId(), req.title());
        return toSessionResponse(s);
    }

    @GetMapping
    public Page<SessionResponse> listSessions(@RequestParam String userId,
                                              @PageableDefault(size = 20) Pageable pageable) {
        return chatService.listSessions(userId, pageable).map(this::toSessionResponse);
    }

    @PatchMapping("/{id}/rename")
    public void rename(@PathVariable UUID id, @RequestBody RenameRequest req) {
        chatService.renameSession(id, req.title());
    }

    @PatchMapping("/{id}/favorite")
    public void favorite(@PathVariable UUID id, @RequestBody ToggleFavoriteRequest req) {
        chatService.toggleFavorite(id, req.favorite());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id,
                       @RequestParam(defaultValue = "false") boolean hardDeleteMessages) {
        chatService.deleteSession(id, hardDeleteMessages);
    }

    // --- Message APIs ---

    @PostMapping("/{id}/messages")
    public MessageResponse addMessage(@PathVariable UUID id, @RequestBody AddMessageRequest req) {
        try {
            String contextJson = req.context() != null ? mapper.writeValueAsString(req.context()) : null;
            String metadataJson = req.metadata() != null ? mapper.writeValueAsString(req.metadata()) : null;
            ChatMessage m = chatService.addMessage(id, req.sender(), req.content(), contextJson, metadataJson);
            return toMessageResponse(m);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize JSON fields", e);
        }
    }

    @GetMapping("/{id}/messages")
    public Page<MessageResponse> getMessages(@PathVariable UUID id,
                                             @PageableDefault(size = 50) Pageable pageable) {
        return chatService.getMessages(id, pageable).map(this::toMessageResponse);
    }

    // --- Mapping helpers ---

    private SessionResponse toSessionResponse(ChatSession s) {
        return new SessionResponse(
                s.getId(),
                s.getUserId(),
                s.getTitle(),
                s.isFavorite(),
                s.isDeleted(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }

    @SuppressWarnings("unchecked")
    private MessageResponse toMessageResponse(ChatMessage m) {
        Map<String, Object> context = null;
        Map<String, Object> metadata = null;
        try {
            if (m.getContextJson() != null) {
                context = mapper.readValue(m.getContextJson(), Map.class);
            }
            if (m.getMetadataJson() != null) {
                metadata = mapper.readValue(m.getMetadataJson(), Map.class);
            }
        } catch (Exception ignored) {}
        return new MessageResponse(
                m.getId(),
                m.getSession().getId(),
                m.getSender(),
                m.getContent(),
                context,
                metadata,
                m.getCreatedAt()
        );
    }
}
