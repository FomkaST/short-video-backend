package com.shortvideo.backend.video;

import java.time.Instant;

public record Comment(String author, String text, Instant createdAt) {}
