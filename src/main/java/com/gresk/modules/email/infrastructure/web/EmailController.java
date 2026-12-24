package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.command.LinkEmailCommand;
import com.gresk.modules.email.application.command.ReplyToEmailCommand;
import com.gresk.modules.email.application.port.in.GetEmailThreadUseCase;
import com.gresk.modules.email.application.port.in.GetEmailUseCase;
import com.gresk.modules.email.application.port.in.LinkEmailUseCase;
import com.gresk.modules.email.application.port.in.ListInboxUseCase;
import com.gresk.modules.email.application.port.in.ReplyToEmailUseCase;
import com.gresk.modules.email.application.port.in.ReprocessEmailUseCase;
import com.gresk.modules.email.infrastructure.web.dto.EmailDetailResponse;
import com.gresk.modules.email.infrastructure.web.dto.EmailResponse;
import com.gresk.modules.email.infrastructure.web.dto.LinkEmailRequest;
import com.gresk.modules.email.infrastructure.web.dto.ReplyEmailRequest;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promoters/me/emails")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Emails", description = "La bandeja de la promotora: leer, asignar a una producción y contestar")
public class EmailController {

    private final ListInboxUseCase listInbox;
    private final GetEmailUseCase getEmail;
    private final GetEmailThreadUseCase getThread;
    private final LinkEmailUseCase linkEmail;
    private final ReplyToEmailUseCase replyToEmail;
    private final ReprocessEmailUseCase reprocessEmail;
    private final EmailWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Mi bandeja", description = "Recibidos y enviados, el más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de correos, sin el texto")
    public PageResponse<EmailResponse> inbox(@RequestParam(defaultValue = "0") int page,
                                             @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listInbox.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{emailId}")
    @Operation(summary = "Un correo, con su texto", description = """
            `processingStatus` dice si ya está clasificado. Si falló, `lastError` dice por qué: `AI_UNAVAILABLE`, `AI_BAD_RESPONSE`, \
            `AI_LIMIT_REACHED` o `UNEXPECTED`.""")
    @ApiResponse(responseCode = "200", description = "El correo", content = @Content(examples = @ExampleObject("""
            {"id": "0b6f2c1e-8a55-4d0e-9d2b-3f1f6c1f9a10", "eventId": null, "showId": "7f8b1c52-6a0e-4f0b-8e2d-0d7a5e6b9c11", "linkStatus": "LINKED",
             "messageIdExternal": "18f2a", "threadIdExternal": "18f1b", "fromAddress": "booking@sala.example", "fromName": "Sala Ejemplo",
             "toAddresses": ["promotora@example.com"], "subject": "Rider actualizado", "bodyText": "Hola, os paso el rider…", "bodyHtml": null,
             "classification": "RIDER", "classificationConfidence": 0.97, "processingStatus": "DONE", "receivedAt": "2026-12-01T10:00:00Z",
             "processedAt": "2026-12-01T10:00:04Z", "direction": "INBOUND", "lastError": null}""")))
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public EmailDetailResponse detail(@PathVariable UUID emailId) {
        return mapper.toDetailResponse(getEmail.execute(emailId, security.currentUserId()));
    }

    @GetMapping("/{emailId}/thread")
    @Operation(summary = "La conversación de un correo", description = "Recibidos y enviados del mismo hilo, el más antiguo primero.")
    @ApiResponse(responseCode = "200", description = "Una página de mensajes")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public PageResponse<EmailDetailResponse> thread(@PathVariable UUID emailId, @RequestParam(defaultValue = "0") int page,
                                                    @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getThread.execute(emailId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toDetailResponse));
    }

    @PatchMapping("/{emailId}/link")
    @Operation(summary = "Asignar un correo", description = """
            A una producción, a un evento o a "general", que es a ninguno. Exactamente una de las tres. El resto de la conversación le sigue, salvo lo \
            que ya estuviera asignado a otro sitio.""")
    @ApiResponse(responseCode = "200", description = "El correo, ya asignado")
    @ApiResponse(responseCode = "404", description = "El correo, la producción o el evento no existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No se ha indicado exactamente una opción")
    public EmailDetailResponse link(@PathVariable UUID emailId, @Valid @RequestBody LinkEmailRequest request) {
        return mapper.toDetailResponse(linkEmail.link(new LinkEmailCommand(emailId, security.currentUserId(), request.eventId(), request.showId(),
                Boolean.TRUE.equals(request.general()))));
    }

    @DeleteMapping("/{emailId}/link")
    @Operation(summary = "Quitar la asignación de un correo", description = "Vuelve a la cola \"Sin asignar\", y con él su conversación.")
    @ApiResponse(responseCode = "200", description = "El correo, sin asignar")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public EmailDetailResponse unlink(@PathVariable UUID emailId) {
        return mapper.toDetailResponse(linkEmail.unlink(emailId, security.currentUserId()));
    }

    @PostMapping(value = "/{emailId}/reply", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Contestar a un correo", description = "Sale del Gmail de la promotora, en el mismo hilo.")
    @ApiResponse(responseCode = "200", description = "El mensaje enviado")
    @ApiResponse(responseCode = "400", description = "Falta el texto o no hay a quién contestar")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Gmail no está conectado o no deja enviar")
    @ApiResponse(responseCode = "502", description = "Gmail no lo ha enviado")
    public EmailDetailResponse reply(@PathVariable UUID emailId, @Valid @RequestBody ReplyEmailRequest request) {
        return reply(emailId, request, List.of());
    }

    @PostMapping(value = "/{emailId}/reply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Contestar a un correo con ficheros", description = """
            La parte `data` es el JSON con `subject` y `body`; las partes `files`, hasta 10 ficheros y 20 MB en total. Se revisa el formato, el contenido \
            y el antivirus de cada uno antes de enviar nada.""")
    @ApiResponse(responseCode = "200", description = "El mensaje enviado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Gmail no está conectado o no deja enviar")
    @ApiResponse(responseCode = "422", description = "Algún fichero no se admite")
    @ApiResponse(responseCode = "502", description = "Gmail no lo ha enviado")
    @ApiResponse(responseCode = "503", description = "El antivirus no contesta")
    public EmailDetailResponse replyWithFiles(@PathVariable UUID emailId, @RequestPart("data") @Valid ReplyEmailRequest request,
                                              @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return reply(emailId, request, files == null ? List.of()
                : files.stream().map(FileUploads::raw).filter(file -> !file.isEmpty()).toList());
    }

    private EmailDetailResponse reply(UUID emailId, ReplyEmailRequest request, List<FileUpload> files) {
        return mapper.toDetailResponse(replyToEmail.execute(
                new ReplyToEmailCommand(emailId, security.currentUserId(), request.subject(), request.body(), files)));
    }

    @PostMapping("/{emailId}/reprocess")
    @Operation(summary = "Volver a clasificar un correo que falló", description = "Se hace en segundo plano.")
    @ApiResponse(responseCode = "200", description = "El correo, otra vez pendiente")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "No había fallado")
    public EmailDetailResponse reprocess(@PathVariable UUID emailId) {
        return mapper.toDetailResponse(reprocessEmail.execute(emailId, security.currentUserId()));
    }
}
