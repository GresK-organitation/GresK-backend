package com.gresk.modules.email.application.command;

import com.gresk.shared.domain.FileUpload;

import java.util.List;
import java.util.UUID;

/** @param subject null o vacío para contestar con "Re: …" */
public record ReplyToEmailCommand(UUID emailId, UUID promoterId, String subject, String body, List<FileUpload> files) {}
