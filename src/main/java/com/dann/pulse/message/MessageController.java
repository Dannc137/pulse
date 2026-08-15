package com.dann.pulse.message;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

@RestController
public class MessageController {

    private final MessageRepository repository;

    public MessageController(MessageRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/messages")
    public List<ChatMessage> recent() {
        return repository.findTop50ByOrderBySentAtDesc()
                .stream()
                .map(m -> new ChatMessage(m.getSender(), m.getContent(), m.getSentAt()))
                .sorted(Comparator.comparing(ChatMessage::sentAt))
                .toList();
    }
}