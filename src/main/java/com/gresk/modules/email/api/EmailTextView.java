package com.gresk.modules.email.api;

/** Lo que dice un correo. Puede faltar todo ({@code null}). */
public record EmailTextView(String subject, String body, String fromName) {}
