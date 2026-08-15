package com.dann.pulse.ws;

import com.dann.pulse.message.ChatMessage;
import com.dann.pulse.message.Message;
import com.dann.pulse.message.MessageRepository;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final MessageRepository repository;
    private final ObjectMapper objectMapper;

    public ChatHandler(MessageRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        System.out.println("OPEN  " + session.getId() + " (total: " + sessions.size() + ")");
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage frame) throws Exception {
        ChatMessage incoming = objectMapper.readValue(frame.getPayload(), ChatMessage.class);

        if (incoming.content() == null || incoming.content().isBlank()) {
            return;
        }

        // 1. SAVE FIRST — this is the durable record
        Message saved = repository.save(new Message(incoming.sender(), incoming.content()));

        // 2. THEN broadcast — best effort
        ChatMessage outgoing = new ChatMessage(saved.getSender(), saved.getContent(), saved.getSentAt());
        String json = objectMapper.writeValueAsString(outgoing);
        broadcast(json);
    }

    private void broadcast(String json) {
        for (WebSocketSession other : sessions) {
            if (!other.isOpen()) continue;
            try {
                synchronized (other) {
                    other.sendMessage(new TextMessage(json));
                }
            } catch (IOException e) {
                System.out.println("SEND FAILED " + other.getId());
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        System.out.println("CLOSE " + session.getId() + " " + status + " (total: " + sessions.size() + ")");
    }
}