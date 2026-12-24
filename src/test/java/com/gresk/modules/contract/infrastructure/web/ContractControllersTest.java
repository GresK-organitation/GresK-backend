package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.command.CreateContractCommand;
import com.gresk.modules.contract.application.dto.ContractPdf;
import com.gresk.modules.contract.application.dto.ContractWithLook;
import com.gresk.modules.contract.application.port.in.ArchiveContractUseCase;
import com.gresk.modules.contract.application.port.in.AssignContractUseCase;
import com.gresk.modules.contract.application.port.in.CancelContractUseCase;
import com.gresk.modules.contract.application.port.in.CloneContractUseCase;
import com.gresk.modules.contract.application.port.in.CreateContractUseCase;
import com.gresk.modules.contract.application.port.in.GenerateContractPdfUseCase;
import com.gresk.modules.contract.application.port.in.GetContractAuditTrailUseCase;
import com.gresk.modules.contract.application.port.in.GetContractUseCase;
import com.gresk.modules.contract.application.port.in.GetPublicContractUseCase;
import com.gresk.modules.contract.application.port.in.ListContractVersionsUseCase;
import com.gresk.modules.contract.application.port.in.ListContractsUseCase;
import com.gresk.modules.contract.application.port.in.ReopenContractUseCase;
import com.gresk.modules.contract.application.port.in.SaveContractVersionUseCase;
import com.gresk.modules.contract.application.port.in.SendContractByEmailUseCase;
import com.gresk.modules.contract.application.port.in.SendContractUseCase;
import com.gresk.modules.contract.application.port.in.ShareContractUseCase;
import com.gresk.modules.contract.application.port.in.SignContractUseCase;
import com.gresk.modules.contract.application.port.in.SignedPdfUseCase;
import com.gresk.modules.contract.application.port.in.UpdateContractUseCase;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.exception.SignedPdfNotFoundException;
import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.Contracts;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.infrastructure.web.mapper.ContractWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.share.ShareLink;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({ContractController.class, ContractSignatureController.class, ContractSharingController.class, ContractHistoryController.class,
        PublicContractController.class, ContractWebMapper.class, SecurityContextService.class})
class ContractControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final String CONTRACTS = "/api/v1/contracts";

    @Autowired private MockMvc mvc;
    @MockitoBean private CreateContractUseCase create;
    @MockitoBean private GetContractUseCase getContract;
    @MockitoBean private ListContractsUseCase list;
    @MockitoBean private UpdateContractUseCase update;
    @MockitoBean private CloneContractUseCase cloneContract;
    @MockitoBean private AssignContractUseCase assign;
    @MockitoBean private SendContractUseCase send;
    @MockitoBean private SignContractUseCase sign;
    @MockitoBean private ArchiveContractUseCase archive;
    @MockitoBean private CancelContractUseCase cancel;
    @MockitoBean private ReopenContractUseCase reopen;
    @MockitoBean private SignedPdfUseCase signedPdf;
    @MockitoBean private GenerateContractPdfUseCase pdf;
    @MockitoBean private ShareContractUseCase share;
    @MockitoBean private SendContractByEmailUseCase email;
    @MockitoBean private SaveContractVersionUseCase saveVersion;
    @MockitoBean private ListContractVersionsUseCase versions;
    @MockitoBean private GetContractAuditTrailUseCase trail;
    @MockitoBean private GetPublicContractUseCase publicContract;

    private final Contract contract = Contracts.draft(PROMOTER);
    private final UUID id = contract.getId().value();
    private final String url = CONTRACTS + "/" + id;

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return request.with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return mine(request).contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void crear_devuelve201ConSuDireccion() throws Exception {
        when(create.execute(any())).thenReturn(contract);
        when(cloneContract.execute(id, PROMOTER)).thenReturn(contract);
        UUID event = UUID.randomUUID();
        String body = "{\"type\":\"PERFORMANCE\",\"partyAName\":\"P\",\"partyACountry\":\"fr\",\"partyATaxResident\":false,\"linkedEventId\":\"" + event + "\"}";
        mvc.perform(send(post(CONTRACTS), body)).andExpect(status().isCreated()).andExpect(header().string("Location", url))
                .andExpect(jsonPath("$.referenceNumber").value("GRK-2026-001")).andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.partyB.country").value("FR")).andExpect(jsonPath("$.feeAmount").value(1500.5))
                .andExpect(jsonPath("$.withholdingTax.type").value("IRNR_NON_RESIDENT")).andExpect(jsonPath("$.clauses.length()").value(2))
                .andExpect(jsonPath("$.hasSignedPdf").value(false)).andExpect(jsonPath("$.signedPdfKey").doesNotExist());
        mvc.perform(send(post(CONTRACTS + "/from-template"), body)).andExpect(status().isCreated()).andExpect(header().string("Location", url));
        mvc.perform(mine(post(url + "/clone"))).andExpect(status().isCreated());
        ContractParty partyA = new ContractParty("P", null, null, null, null, null, "FR", false);
        verify(create).execute(new CreateContractCommand(PROMOTER, ContractType.PERFORMANCE, partyA, false, null, null));
        verify(create).execute(new CreateContractCommand(PROMOTER, ContractType.PERFORMANCE, partyA, true, event, null));
    }

    @Test
    void lasListas_vanPorPaginasDe100ComoMucho() throws Exception {
        when(list.execute(any(), any(), any(), any())).thenAnswer(call -> new PageResult<>(List.of(contract), call.getArgument(3), 7));
        when(versions.execute(any(), any(), any())).thenAnswer(call -> new PageResult<>(List.of(contract.saveVersion("v", "ana")), call.getArgument(2), 1));
        when(trail.execute(any(), any(), any())).thenAnswer(call -> new PageResult<>(
                List.of(AuditTrailEntry.now(contract.getId(), AuditAction.CREATED, "ana", null)), call.getArgument(2), 1));
        for (String path : List.of(CONTRACTS, url + "/versions", url + "/audit-trail")) {
            mvc.perform(mine(get(path).param("size", "500"))).andExpect(status().isOk()).andExpect(jsonPath("$.size").value(100))
                    .andExpect(jsonPath("$.content.length()").value(1));
            mvc.perform(mine(get(path).param("page", "-1"))).andExpect(status().isBadRequest());
        }
        mvc.perform(mine(get(CONTRACTS).param("status", "SIGNED").param("type", "TICKETING"))).andExpect(jsonPath("$.total").value(7))
                .andExpect(jsonPath("$.content[0].partyBName").value("Agencia Sur")).andExpect(jsonPath("$.content[0].perfEventDate").value("2027-05-01"));
        verify(list).execute(PROMOTER, ContractStatus.SIGNED, ContractType.TICKETING, PageQuery.of(0, 20));
        mvc.perform(mine(get(url + "/versions"))).andExpect(jsonPath("$.content[0].jurisdiction").value("Barcelona"));
        mvc.perform(mine(get(url + "/audit-trail"))).andExpect(jsonPath("$.content[0].action").value("CREATED"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "POST | /contracts               | {}",
            "POST | /contracts               | {\"type\":\"OTRO\"}",
            "POST | /contracts               | {\"type\":\"PERFORMANCE\",\"partyACountry\":\"ESP\"}",
            "POST | /contracts/from-template | {\"type\":\"PERFORMANCE\",\"linkedEventId\":\"no\"}",
            "PUT  | /contracts/x             | {\"feeAmount\":-1}",
            "PUT  | /contracts/x             | {\"feeAmount\":10000000000}",
            "PUT  | /contracts/x             | {\"feeCurrency\":\"NADA\"}",
            "PUT  | /contracts/x             | {\"perfDurationMinutes\":-1}",
            "PUT  | /contracts/x             | {\"paymentTerms\":[{\"percentage\":101}]}",
            "PUT  | /contracts/x             | {\"paymentTerms\":[null]}",
            "PUT  | /contracts/x             | {\"clauses\":[null]}",
            "PUT  | /contracts/x             | {\"withholdingTax\":{\"type\":\"IRPF_DOMESTIC\",\"ratePercentage\":101}}",
            "PUT  | /contracts/x             | {\"partyB\":{\"country\":\"ESP\"}}",
            "PUT  | /contracts/x             | {\"layout\":{\"accentColor\":\"rojo\"}}",
            "PUT  | /contracts/x             | {\"contractDate\":\"ayer\"}",
            "PUT  | /contracts/x/link        | {\"showId\":\"no\"}",
            "POST | /contracts/x/email       | {\"to\":\"a@b.com, c@d.com\",\"subject\":\"a\",\"message\":\"b\",\"attachPdf\":true}",
            "GET  | /contracts?status=OTRO   | {}",
            "GET  | /contracts/no-es-un-id   | {}"})
    void datosNoValidos_devuelven400(String method, String path, String body) throws Exception {
        String real = "/api/v1" + path.trim().replaceFirst("/x(?=/|$)", "/" + UUID.randomUUID());
        mvc.perform(send(request(HttpMethod.valueOf(method.trim()), real), body)).andExpect(status().isBadRequest());
        verifyNoInteractions(create, update, assign, email, list);
    }

    @Test
    void losTextosDemasiadoLargos_devuelven400() throws Exception {
        String longText = "x".repeat(1001);
        mvc.perform(send(post(url + "/versions"), "{\"changeSummary\":\"" + longText + "\"}")).andExpect(status().isBadRequest());
        for (String field : List.of("perfVenue", "perfShowTime", "jurisdiction", "contractCity")) {
            mvc.perform(send(put(url), "{\"" + field + "\":\"" + longText + "\"}")).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(update, saveVersion);
    }

    @Test
    void guardarYAsignar_lleganAlCasoDeUso() throws Exception {
        when(getContract.execute(id, PROMOTER)).thenReturn(contract);
        when(update.execute(any())).thenReturn(contract);
        when(assign.assign(any(), any(), any(), anyBoolean())).thenReturn(contract);
        when(assign.unassign(id, PROMOTER)).thenReturn(contract);
        UUID show = UUID.randomUUID();
        mvc.perform(mine(get(url))).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()));
        mvc.perform(send(put(url), "{}")).andExpect(status().isOk());
        verify(update).execute(argThat(command -> command.partyA() == null && command.clauses() == null && command.layout() == null
                && command.financial().orNull() == null && command.performance().orNull() == null));
        mvc.perform(send(put(url), "{\"partyB\":{\"name\":\"B\"},\"feeAmount\":10,\"clauses\":[{\"order\":1,\"title\":\"A\",\"content\":\"b\"}],"
                + "\"layout\":{\"accentColor\":\"\"}}")).andExpect(status().isOk());
        verify(update).execute(argThat(command -> command.partyB() != null && command.partyB().taxResident() && command.clauses().size() == 1
                && command.layout().accentColor().equals("#000000") && command.financial().feeCurrency().equals("EUR")));
        mvc.perform(send(put(url + "/link"), "{\"showId\":\"" + show + "\"}")).andExpect(status().isOk());
        mvc.perform(send(put(url + "/link"), "{\"general\":true}")).andExpect(status().isOk());
        mvc.perform(mine(delete(url + "/linked-event"))).andExpect(status().isOk());
        verify(assign).assign(id, PROMOTER, show, false);
        verify(assign).assign(id, PROMOTER, null, true);
    }

    @Test
    void elCaminoHastaLaFirma() throws Exception {
        when(send.execute(id, PROMOTER)).thenReturn(contract);
        when(sign.execute(id, PROMOTER)).thenReturn(contract);
        when(archive.execute(id, PROMOTER)).thenReturn(contract);
        when(cancel.execute(id, PROMOTER)).thenThrow(new InvalidContractStatusTransitionException("No se puede cancelar un contrato firmado"));
        when(reopen.execute(id, PROMOTER)).thenThrow(new ContractNotFoundException(id));
        for (String step : List.of("/send", "/sign", "/archive")) mvc.perform(mine(post(url + step))).andExpect(status().isOk());
        mvc.perform(mine(post(url + "/cancel"))).andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("INVALID_CONTRACT_STATUS_TRANSITION"))
                .andExpect(jsonPath("$.detail").value("No se puede cancelar un contrato firmado"));
        mvc.perform(mine(post(url + "/reopen"))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CONTRACT_NOT_FOUND"));

        when(signedPdf.upload(eq(id), eq(PROMOTER), any())).thenReturn(contract);
        when(signedPdf.downloadUrl(id, PROMOTER)).thenReturn("https://s3.test/x");
        mvc.perform(mine(multipart(url + "/signed-pdf").file("file", new byte[]{1}))).andExpect(status().isOk());
        mvc.perform(mine(multipart(url + "/signed-pdf"))).andExpect(status().isBadRequest());
        mvc.perform(mine(get(url + "/signed-pdf"))).andExpect(status().isOk()).andExpect(jsonPath("$.url").value("https://s3.test/x"));
        when(signedPdf.downloadUrl(id, PROMOTER)).thenThrow(new SignedPdfNotFoundException(contract.getId()));
        mvc.perform(mine(get(url + "/signed-pdf"))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("SIGNED_PDF_NOT_FOUND"));
    }

    @Test
    void compartirDescargarYEnviar() throws Exception {
        contract.generateShareToken();
        when(share.open(any(), any(), any())).thenReturn(contract);
        when(share.find(id, PROMOTER)).thenReturn(new ShareLink(null, null, 0, null, null));
        when(pdf.execute(id, PROMOTER)).thenReturn(new ContractPdf(contract, new byte[]{1}));
        when(email.execute(eq(id), eq(PROMOTER), any())).thenReturn(contract);
        when(saveVersion.execute(eq(id), eq(PROMOTER), any())).thenAnswer(call -> contract.saveVersion(call.getArgument(2), "ana"));

        mvc.perform(mine(post(url + "/share-link"))).andExpect(status().isOk()).andExpect(jsonPath("$.shareToken").value(contract.getShareToken()));
        mvc.perform(send(post(url + "/share-link"), "{\"expiresInDays\":7}")).andExpect(status().isOk());
        verify(share).open(id, PROMOTER, null);
        verify(share).open(id, PROMOTER, 7);
        mvc.perform(mine(get(url + "/share-link"))).andExpect(status().isOk()).andExpect(jsonPath("$.token").isEmpty());
        mvc.perform(mine(delete(url + "/share-link"))).andExpect(status().isNoContent());
        mvc.perform(mine(get(url + "/pdf"))).andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"contract-" + id + ".pdf\""));

        String message = "{\"to\":\"sur@example.com\",\"subject\":\"a\",\"message\":\"b\",\"attachPdf\":%s,\"includeLink\":false}";
        mvc.perform(send(post(url + "/email"), message.formatted(true))).andExpect(status().isOk());
        mvc.perform(send(post(url + "/email"), message.formatted(false))).andExpect(status().isUnprocessableEntity());
        mvc.perform(mine(post(url + "/versions"))).andExpect(status().isCreated()).andExpect(jsonPath("$.versionNumber").value(2));
        mvc.perform(send(post(url + "/versions"), "{\"changeSummary\":\"Sube el caché\"}")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.changeSummary").value("Sube el caché")).andExpect(jsonPath("$.status").value("CURRENT"));
    }

    @Test
    void elEnlacePublico_seAbreSinCuenta_yNoEnsenaCorreosNiDatosInternos() throws Exception {
        contract.send();
        Logo logo = Logo.create(contract.getPromoterId(), new byte[]{1}, "image/png");
        when(publicContract.execute("token")).thenReturn(new ContractWithLook(contract, "Rosalía", logo));
        mvc.perform(get(CONTRACTS + "/public/token")).andExpect(status().isOk())
                .andExpect(jsonPath("$.clauses[0].content").value("Rosalía actúa en Sala Apolo."))
                .andExpect(jsonPath("$.look.logoDataUrl").value("data:image/png;base64,AQ=="))
                .andExpect(jsonPath("$.partyA.name").value("Mi Promotora SL")).andExpect(jsonPath("$.partyA.email").isEmpty())
                .andExpect(jsonPath("$.partyB.email").isEmpty()).andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.promoterId").doesNotExist()).andExpect(jsonPath("$.withholdingTax").doesNotExist());

        Contract old = Contracts.draft(PROMOTER, Contracts.empty(), ContractLinks.none());
        old.design(null);
        when(publicContract.execute("antiguo")).thenReturn(new ContractWithLook(old, null, null));
        mvc.perform(get(CONTRACTS + "/public/antiguo")).andExpect(status().isOk()).andExpect(jsonPath("$.look.accentColor").value("#000000"))
                .andExpect(jsonPath("$.look.logoDataUrl").isEmpty()).andExpect(jsonPath("$.paymentTerms").isEmpty());
        when(publicContract.execute("otro")).thenThrow(ContractNotFoundException.forLink());
        mvc.perform(get(CONTRACTS + "/public/otro")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CONTRACT_NOT_FOUND"));
    }

    @Test
    void soloParaPromotoras() throws Exception {
        for (String path : List.of(CONTRACTS, url, url + "/pdf", url + "/share-link", url + "/signed-pdf", url + "/versions", url + "/audit-trail")) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
            mvc.perform(get(path).with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
        }
        mvc.perform(post(url + "/sign").with(fan(UUID.randomUUID()))).andExpect(status().isForbidden());
    }
}
