package com.gresk.modules.email.domain.model.valueobject;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lo que dice un correo. Llega de fuera: los campos cortos se recortan a lo que cabe en la base de datos y se quita el carácter nulo, que
 * PostgreSQL no admite, para que un correo raro no se quede sin guardar.
 *
 * @param headers         cabeceras con el nombre en minúsculas
 * @param attachmentNames solo los nombres: sirven para clasificar aunque el cuerpo esté vacío
 */
public record EmailContent(String fromAddress, String fromName, List<String> toAddresses, String subject, String bodyText, String bodyHtml,
                           Map<String, String> headers, List<String> attachmentNames) {

    public static final String UNKNOWN_SENDER = "unknown";

    private static final int MAX_ADDRESS = 300;
    private static final int MAX_NAME = 200;
    private static final int MAX_SUBJECT = 500;

    public EmailContent {
        fromAddress = fromAddress == null || fromAddress.isBlank() ? UNKNOWN_SENDER : clean(fromAddress, MAX_ADDRESS);
        fromName = clean(fromName, MAX_NAME);
        toAddresses = toAddresses == null ? List.of() : toAddresses.stream().map(EmailContent::clean).toList();
        subject = clean(subject, MAX_SUBJECT);
        bodyText = clean(bodyText);
        bodyHtml = clean(bodyHtml);
        headers = headers == null ? Map.of() : headers.entrySet().stream().filter(header -> header.getValue() != null)
                .collect(Collectors.toUnmodifiableMap(header -> clean(header.getKey()), header -> clean(header.getValue()), (first, second) -> first));
        attachmentNames = attachmentNames == null ? List.of() : attachmentNames.stream().map(EmailContent::clean).toList();
    }

    public String header(String name) {
        return headers.get(name);
    }

    public String senderName() {
        return fromName != null ? fromName : fromAddress;
    }

    /** "Re: …", sin repetirlo si ya lo lleva. */
    public String replySubject() {
        String original = subject == null ? "" : subject;
        return original.toLowerCase(Locale.ROOT).startsWith("re:") ? original : "Re: " + original;
    }

    private static String clean(String text) {
        return text == null ? null : text.replace("\0", "");
    }

    private static String clean(String text, int max) {
        String clean = clean(text);
        return clean == null || clean.length() <= max ? clean : clean.substring(0, max);
    }
}
