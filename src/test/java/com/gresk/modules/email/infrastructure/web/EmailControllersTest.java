package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.application.command.ApproveDraftReplyCommand;
import com.gresk.modules.email.application.command.ReplyToEmailCommand;
import com.gresk.modules.email.application.port.in.ApproveDraftReplyUseCase;
import com.gresk.modules.email.application.port.in.ConfirmRiderVersionUseCase;
import com.gresk.modules.email.application.port.in.DiscardDraftUseCase;
import com.gresk.modules.email.application.port.in.EditDraftUseCase;
import com.gresk.modules.email.application.port.in.GetActiveRiderUseCase;
import com.gresk.modules.email.application.port.in.GetAttachmentDownloadUrlUseCase;
import com.gresk.modules.email.application.port.in.GetDraftUseCase;
import com.gresk.modules.email.application.port.in.GetEmailThreadUseCase;
import com.gresk.modules.email.application.port.in.GetEmailUseCase;
import com.gresk.modules.email.application.port.in.GetRiderVersionUseCase;
import com.gresk.modules.email.application.port.in.LinkEmailUseCase;
import com.gresk.modules.email.application.port.in.ListEmailAttachmentsUseCase;
import com.gresk.modules.email.application.port.in.ListInboxUseCase;
import com.gresk.modules.email.application.port.in.ListPendingDraftsUseCase;
import com.gresk.modules.email.application.port.in.ListRiderVersionsUseCase;
import com.gresk.modules.email.application.port.in.ListShowDocumentsUseCase;
import com.gresk.modules.email.application.port.in.ReplyToEmailUseCase;
import com.gresk.modules.email.application.port.in.ReprocessEmailUseCase;
import com.gresk.modules.email.application.port.in.ReviewEmailAttachmentUseCase;
import com.gresk.modules.email.application.port.in.SaveRiderVersionUseCase;
import com.gresk.modules.email.domain.exception.InvalidDraftReplyStatusException;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.ProcessingFailure;
import com.gresk.modules.email.domain.model.valueobject.ReceivedFile;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.Callers;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.gresk.modules.email.EmailFixtures.PROMOTER;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({EmailController.class, DraftReplyController.class, EmailAttachmentController.class, EmailRiderController.class, EmailWebMapper.class, SecurityContextService.class})
class EmailControllersTest {

    private static final String ME = "/api/v1/promoters/me";
    private static final UUID ID = UUID.randomUUID();

    @Autowired private MockMvc mvc;
    @MockitoBean private ListInboxUseCase listInbox;
    @MockitoBean private GetEmailUseCase getEmail;
    @MockitoBean private GetEmailThreadUseCase getThread;
    @MockitoBean private LinkEmailUseCase linkEmail;
    @MockitoBean private ReplyToEmailUseCase reply;
    @MockitoBean private ReprocessEmailUseCase reprocess;
    @MockitoBean private ListPendingDraftsUseCase listPending;
    @MockitoBean private GetDraftUseCase getDraft;
    @MockitoBean private EditDraftUseCase editDraft;
    @MockitoBean private ApproveDraftReplyUseCase approveDraft;
    @MockitoBean private DiscardDraftUseCase discardDraft;
    @MockitoBean private ListEmailAttachmentsUseCase listAttachments;
    @MockitoBean private ListShowDocumentsUseCase listDocuments;
    @MockitoBean private GetAttachmentDownloadUrlUseCase downloadUrl;
    @MockitoBean private ReviewEmailAttachmentUseCase review;
    @MockitoBean private GetActiveRiderUseCase activeRider;
    @MockitoBean private ListRiderVersionsUseCase listVersions;
    @MockitoBean private GetRiderVersionUseCase getVersion;
    @MockitoBean private SaveRiderVersionUseCase saveVersion;
    @MockitoBean private ConfirmRiderVersionUseCase confirmVersion;

    @Test
    void lasListasTienenUnMaximo() throws Exception {
        when(listInbox.execute(any(), any())).thenAnswer(call -> new PageResult<>(List.of(EmailFixtures.received("Hola", "")), call.getArgument(1), 1));
        as(get(ME + "/emails?size=5000")).andExpect(status().isOk()).andExpect(jsonPath("$.size").value(100)).andExpect(jsonPath("$.content[0].subject").value("Hola"));
        as(get(ME + "/emails")).andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void elErrorDeUnCorreoEsUnCodigo() throws Exception {
        EmailMessage failed = EmailFixtures.received("Hola", "");
        failed.failProcessing(ProcessingFailure.AI_UNAVAILABLE, 1, Instant.now());
        when(getEmail.execute(ID, PROMOTER.value())).thenReturn(failed);
        as(get(ME + "/emails/" + ID)).andExpect(jsonPath("$.lastError").value("AI_UNAVAILABLE"));
    }

    @Test
    void laRespuestaPuedeLlevarFicheros() throws Exception {
        when(reply.execute(any())).thenReturn(EmailFixtures.sent("sala@example.com"));
        mvc.perform(multipart(ME + "/emails/" + ID + "/reply").file(Callers.json("data", "{\"body\": \"Hola\"}"))
                .file(new MockMultipartFile("files", "a.pdf", "application/pdf", "%PDF".getBytes())).file(new MockMultipartFile("files", "vacio.pdf", null, new byte[0]))
                .with(promoter(PROMOTER.value()))).andExpect(status().isOk()).andExpect(jsonPath("$.direction").value("OUTBOUND"));
        ArgumentCaptor<ReplyToEmailCommand> command = ArgumentCaptor.forClass(ReplyToEmailCommand.class);
        verify(reply).execute(command.capture());
        assertThat(command.getValue().files()).extracting(FileUpload::filename).containsExactly("a.pdf");

        json(post(ME + "/emails/" + ID + "/reply"), "{\"body\": \" \"}").andExpect(status().isBadRequest());
    }

    @Test
    void aprobarAdmiteNoMandarNadaPeroNoUnTextoEnorme() throws Exception {
        EmailDraftReply draft = EmailDraftReply.propose(EmailFixtures.received("Hola", ""), EmailClassification.RIDER, "Re: Hola", "Vale");
        when(approveDraft.execute(new ApproveDraftReplyCommand(ID, PROMOTER.value(), null))).thenReturn(draft)
                .thenThrow(new InvalidDraftReplyStatusException("Ya se envió"));

        as(post(ME + "/drafts/" + ID + "/approve")).andExpect(status().isOk()).andExpect(jsonPath("$.draftType").value("RIDER"));
        as(post(ME + "/drafts/" + ID + "/approve")).andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("Ya se envió"));
        json(post(ME + "/drafts/" + ID + "/approve"), "{\"editedBody\": \"" + "x".repeat(20001) + "\"}").andExpect(status().isBadRequest());
        json(put(ME + "/drafts/" + ID), "{\"body\": \"\"}").andExpect(status().isBadRequest());
    }

    @Test
    void revisarUnAdjuntoExigeUnaDecision() throws Exception {
        EmailAttachment attachment = EmailAttachment.receive(EmailAttachmentId.generate(), EmailFixtures.received("Hola", ""),
                new ReceivedFile("1", "a.pdf", "application/pdf", 4, "x"), "clave", AttachmentKind.OTRO);
        when(review.accept(ID, PROMOTER.value(), AttachmentKind.RIDER)).thenReturn(attachment);
        when(review.reject(ID, PROMOTER.value())).thenReturn(attachment);

        json(patch(ME + "/attachments/" + ID + "/review"), "{\"decision\": \"ACCEPT\", \"kind\": \"RIDER\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.filename").value("a.pdf"));
        json(patch(ME + "/attachments/" + ID + "/review"), "{\"decision\": \"REJECT\"}").andExpect(status().isOk());
        json(patch(ME + "/attachments/" + ID + "/review"), "{}").andExpect(status().isBadRequest());
    }

    @Test
    void unRiderPropuestoSeDistingueDeUnoConfirmado() throws Exception {
        EmailRiderVersion version = EmailRiderVersion.proposedByAi(ID, null, Map.of("monitores", 4), EmailMessageId.generate());
        when(getVersion.execute(ID, ID, PROMOTER.value())).thenReturn(version);
        as(get(ME + "/events/" + ID + "/rider/versions/" + ID + "/diff")).andExpect(jsonPath("$.createdBy").value("AI")).andExpect(jsonPath("$.confirmedAt").isEmpty());
        mvc.perform(post(ME + "/events/" + ID + "/rider/versions/" + ID + "/confirm").with(fan(ID))).andExpect(status().isForbidden());
    }

    private ResultActions as(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.with(promoter(PROMOTER.value())));
    }

    private ResultActions json(MockHttpServletRequestBuilder request, String body) throws Exception {
        return as(request.contentType(APPLICATION_JSON).content(body));
    }
}
