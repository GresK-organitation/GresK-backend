package com.gresk.modules.email.api;

public record MailAttachment(String filename, String mimeType, byte[] content) {}
