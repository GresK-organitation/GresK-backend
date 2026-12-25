package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.dto.BrandingWithLogo;
import com.gresk.modules.contract.application.port.in.BrandingUseCase;
import com.gresk.modules.contract.application.port.in.CompanyProfileUseCase;
import com.gresk.modules.contract.application.port.in.CreateClauseTemplateUseCase;
import com.gresk.modules.contract.application.port.in.DeactivateClauseTemplateUseCase;
import com.gresk.modules.contract.application.port.in.DeleteContractBlueprintUseCase;
import com.gresk.modules.contract.application.port.in.GetContractBlueprintUseCase;
import com.gresk.modules.contract.application.port.in.ListClauseTemplatesUseCase;
import com.gresk.modules.contract.application.port.in.ListContractBlueprintsUseCase;
import com.gresk.modules.contract.application.port.in.ListCounterpartiesUseCase;
import com.gresk.modules.contract.application.port.in.SaveContractBlueprintUseCase;
import com.gresk.modules.contract.application.port.in.UpdateClauseTemplateUseCase;
import com.gresk.modules.contract.domain.exception.ClauseTemplateNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractBlueprintNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractLogoNotFoundException;
import com.gresk.modules.contract.domain.exception.InvalidLogoException;
import com.gresk.modules.contract.domain.exception.SystemTemplateReadOnlyException;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.Contracts;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintClause;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;
import com.gresk.modules.contract.domain.model.valueobject.ClauseCategory;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.Counterparty;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({ClauseTemplateController.class, ContractBlueprintController.class, CompanyProfileController.class, SecurityContextService.class})
class TemplateControllersTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();
    private static final String CLAUSES = "/api/v1/clause-templates";
    private static final String BLUEPRINTS = "/api/v1/contract-blueprints";
    private static final String CONTRACTS = "/api/v1/contracts";

    @Autowired private MockMvc mvc;
    @MockitoBean private ListClauseTemplatesUseCase listClauses;
    @MockitoBean private CreateClauseTemplateUseCase createClause;
    @MockitoBean private UpdateClauseTemplateUseCase updateClause;
    @MockitoBean private DeactivateClauseTemplateUseCase deactivateClause;
    @MockitoBean private ListContractBlueprintsUseCase listBlueprints;
    @MockitoBean private GetContractBlueprintUseCase getBlueprint;
    @MockitoBean private SaveContractBlueprintUseCase saveBlueprint;
    @MockitoBean private DeleteContractBlueprintUseCase deleteBlueprint;
    @MockitoBean private CompanyProfileUseCase profile;
    @MockitoBean private BrandingUseCase branding;
    @MockitoBean private ListCounterpartiesUseCase counterparties;

    private final ClauseTemplate clause = ClauseTemplate.create(PromoterId.of(PROMOTER),
            new ClauseContent(ClauseCategory.CUSTOM, "Mía", "Texto", List.of(ContractType.PERFORMANCE), null));
    private final ContractBlueprint blueprint = ContractBlueprint.create(PromoterId.of(PROMOTER), new BlueprintContent(ContractType.PERFORMANCE, "Sala",
            List.of(new BlueprintClause("A", "b")), List.of(new PaymentTerm(BigDecimal.TEN, "P", "T", false)), "Madrid", null));

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return request.with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return mine(request).contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void lasClausulas() throws Exception {
        when(createClause.execute(any(), any())).thenReturn(clause);
        when(updateClause.execute(eq(ID), eq(PROMOTER), any())).thenThrow(new SystemTemplateReadOnlyException());
        doThrow(new ClauseTemplateNotFoundException(ID)).when(deactivateClause).execute(ID, PROMOTER);
        String body = "{\"category\":\"CUSTOM\",\"title\":\"Mía\",\"contentTemplate\":\"Texto\",\"applicableTypes\":[\"PERFORMANCE\"]}";
        mvc.perform(send(post(CLAUSES), body)).andExpect(status().isCreated()).andExpect(header().string("Location", CLAUSES + "/" + clause.getId().value()))
                .andExpect(jsonPath("$.jurisdictionScope").value("ANY")).andExpect(jsonPath("$.systemDefault").value(false));
        verify(createClause).execute(PROMOTER, clause.getContent());
        mvc.perform(send(put(CLAUSES + "/" + ID), body)).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("SYSTEM_TEMPLATE_READ_ONLY"));
        mvc.perform(mine(delete(CLAUSES + "/" + ID))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CLAUSE_TEMPLATE_NOT_FOUND"));
        mvc.perform(mine(delete(CLAUSES + "/" + clause.getId().value()))).andExpect(status().isNoContent());
    }

    @Test
    void lasPlantillas() throws Exception {
        when(saveBlueprint.create(any(), any())).thenReturn(blueprint);
        when(saveBlueprint.update(eq(ID), eq(PROMOTER), any())).thenReturn(blueprint);
        when(getBlueprint.execute(ID, PROMOTER)).thenThrow(new ContractBlueprintNotFoundException(ID));
        String body = "{\"type\":\"PERFORMANCE\",\"name\":\"Sala\",\"clauses\":[{\"title\":\"A\",\"content\":\"b\"}],"
                + "\"paymentTerms\":[{\"percentage\":10,\"description\":\"P\",\"method\":\"T\",\"paid\":false}],\"jurisdiction\":\"Madrid\"}";
        mvc.perform(send(post(BLUEPRINTS), body)).andExpect(status().isCreated())
                .andExpect(header().string("Location", BLUEPRINTS + "/" + blueprint.getId().value()))
                .andExpect(jsonPath("$.clauses[0].title").value("A")).andExpect(jsonPath("$.system").value(false));
        verify(saveBlueprint).create(PROMOTER, blueprint.getContent());
        mvc.perform(send(put(BLUEPRINTS + "/" + ID), "{\"type\":\"TICKETING\",\"name\":\"T\",\"layout\":{\"pageNumbers\":true}}")).andExpect(status().isOk());
        mvc.perform(mine(get(BLUEPRINTS + "/" + ID))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CONTRACT_BLUEPRINT_NOT_FOUND"));
        mvc.perform(mine(delete(BLUEPRINTS + "/" + ID))).andExpect(status().isNoContent());
    }

    @Test
    void lasListas_vanPorPaginasDe100ComoMucho() throws Exception {
        when(listClauses.execute(any(), any(), any())).thenAnswer(call -> new PageResult<>(List.of(clause), call.getArgument(2), 1));
        when(listBlueprints.execute(any(), any())).thenAnswer(call -> new PageResult<>(List.of(blueprint), call.getArgument(1), 1));
        when(counterparties.execute(any(), any())).thenAnswer(call -> new PageResult<>(List.of(new Counterparty(ID, Contracts.AGENCY)), call.getArgument(1), 1));
        for (String path : List.of(CLAUSES, BLUEPRINTS, CONTRACTS + "/counterparties")) {
            mvc.perform(mine(get(path).param("size", "500"))).andExpect(status().isOk()).andExpect(jsonPath("$.size").value(100))
                    .andExpect(jsonPath("$.content.length()").value(1));
            mvc.perform(mine(get(path).param("page", "-1"))).andExpect(status().isBadRequest());
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
            mvc.perform(get(path).with(fan(PROMOTER))).andExpect(status().isForbidden());
        }
        mvc.perform(mine(get(CLAUSES).param("type", "TICKETING"))).andExpect(status().isOk());
        verify(listClauses).execute(PROMOTER, ContractType.TICKETING, PageQuery.of(0, 20));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "/clause-templates          | {\"category\":\"CUSTOM\",\"title\":\"\",\"contentTemplate\":\"a\",\"applicableTypes\":[\"PERFORMANCE\"]}",
            "/clause-templates          | {\"category\":\"CUSTOM\",\"title\":\"a\",\"contentTemplate\":\"a\"}",
            "/clause-templates          | {\"category\":\"CUSTOM\",\"title\":\"a\",\"contentTemplate\":\"a\",\"applicableTypes\":[null]}",
            "/clause-templates          | {\"category\":\"OTRA\",\"title\":\"a\",\"contentTemplate\":\"a\",\"applicableTypes\":[\"PERFORMANCE\"]}",
            "/contract-blueprints       | {\"name\":\"a\"}",
            "/contract-blueprints       | {\"type\":\"PERFORMANCE\",\"name\":\" \"}",
            "/contract-blueprints       | {\"type\":\"PERFORMANCE\",\"name\":\"a\",\"clauses\":[null]}",
            "/contract-blueprints       | {\"type\":\"PERFORMANCE\",\"name\":\"a\",\"paymentTerms\":[{\"percentage\":-1}]}",
            "/contracts/company-profile | {\"country\":\"ESP\"}",
            "/contracts/branding        | {\"accentColor\":\"rojo\"}"})
    void datosNoValidos_devuelven400(String path, String body) throws Exception {
        boolean saved = path.trim().startsWith("/contracts/");
        String real = "/api/v1" + path.trim();
        mvc.perform(send(saved ? put(real) : post(real), body)).andExpect(status().isBadRequest());
        verifyNoInteractions(createClause, saveBlueprint, profile, branding);
    }

    @Test
    void losDatosDeEmpresaYLaMarca() throws Exception {
        Logo logo = Logo.create(PromoterId.of(PROMOTER), new byte[]{1}, "image/png");
        BrandingWithLogo found = new BrandingWithLogo(new CompanyBranding(logo.id(), "#FF3B00", "Pie"), logo);
        when(profile.find(PROMOTER)).thenReturn(Optional.empty()).thenReturn(Optional.of(Contracts.PROMOTER));
        when(profile.save(any(), any())).thenAnswer(call -> call.getArgument(1));
        when(branding.find(PROMOTER)).thenReturn(new BrandingWithLogo(CompanyBranding.none(), null));
        when(branding.save(PROMOTER, "#ff3b00", "Pie", false)).thenReturn(found);
        when(branding.uploadLogo(eq(PROMOTER), any())).thenThrow(new InvalidLogoException("El logo tiene que ser una imagen PNG o JPG."));
        when(branding.getLogo(ID, PROMOTER)).thenThrow(new ContractLogoNotFoundException(ID));
        when(branding.getLogo(logo.id(), PROMOTER)).thenReturn(logo);

        mvc.perform(mine(get(CONTRACTS + "/company-profile"))).andExpect(status().isNoContent());
        mvc.perform(mine(get(CONTRACTS + "/company-profile"))).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("ana@example.com"));
        mvc.perform(send(put(CONTRACTS + "/company-profile"), "{\"name\":\"P\",\"country\":\"es\"}")).andExpect(jsonPath("$.country").value("ES"))
                .andExpect(jsonPath("$.taxResident").value(true));
        mvc.perform(mine(get(CONTRACTS + "/branding"))).andExpect(status().isOk()).andExpect(jsonPath("$.logoDataUrl").isEmpty());
        mvc.perform(send(put(CONTRACTS + "/branding"), "{\"accentColor\":\"#ff3b00\",\"footerText\":\"Pie\"}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.logoDataUrl").value("data:image/png;base64,AQ=="));
        mvc.perform(mine(multipart(CONTRACTS + "/branding/logo").file("file", new byte[]{1}))).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INVALID_CONTRACT_BRANDING"));
        mvc.perform(mine(get(CONTRACTS + "/logos/" + logo.id()))).andExpect(status().isOk());
        mvc.perform(mine(get(CONTRACTS + "/logos/" + ID))).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("CONTRACT_LOGO_NOT_FOUND"));
    }
}
