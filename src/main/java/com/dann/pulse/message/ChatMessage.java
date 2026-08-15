package com.dann.pulse.message;

import java.time.Instant;

public record ChatMessage(String sender, String content, Instant sentAt) {}