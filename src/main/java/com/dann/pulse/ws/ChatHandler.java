package com.dann.pulse.ws;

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

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        System.out.println("OPEN  " + session.getId() + " (total: " + sessions.size() + ")");
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();

        for (WebSocketSession other : sessions) {
            if (!other.isOpen()) continue;
            try {
                synchronized (other) {
                    other.sendMessage(new TextMessage(payload));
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