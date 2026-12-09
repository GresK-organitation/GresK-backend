package com.gresk.modules.contract.infrastructure.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.contract.domain.exception.ClauseTemplateNotFoundException;
import com.gresk.modules.contract.domain.exception.ClauseTemplateNotOwnedException;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import com.gresk.modules.contract.domain.service.ContractLinkGuard;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractBlueprintEntity;
import com.gresk.modules.contract.infrastructure.persistence.repository.ContractBlueprintJpaRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Plantillas de contrato: nombre, tipo, cláusulas en orden y valores por defecto. Es un CRUD sin reglas
 * propias más allá de la propiedad, así que va directo al repositorio.
 */
@RestController
@RequestMapping("/api/v1/contract-blueprints")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class ContractBlueprintController {

    private final ContractBlueprintJpaRepository repository;
    private final ContractLinkGuard              linkGuard;
    private final ObjectMapper                   json;

    public record BlueprintClause(String title, String content) {}

    public record BlueprintRequest(
            @NotNull ContractType type,
            @NotBlank @Size(max = 160) String name,
            List<BlueprintClause> clauses,
            List<PaymentTerm> paymentTerms,
            @Size(max = 160) String jurisdiction,
            ContractLayout layout) {}

    public record BlueprintResponse(
            UUID id, ContractType type, String name, boolean system, List<BlueprintClause> clauses,
            List<PaymentTerm> paymentTerms, String jurisdiction, ContractLayout layout) {}

    @GetMapping
    public List<BlueprintResponse> list(@AuthenticationPrincipal String promoterId) {
        return repository.findVisibleTo(UUID.fromString(promoterId)).stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public BlueprintResponse get(@PathVariable UUID id, @AuthenticationPrincipal String promoterId) {
        ContractBlueprintEntity e = find(id);
        if (e.getPromoterId() != null && !e.getPromoterId().equals(UUID.fromString(promoterId))) {
            throw new ClauseTemplateNotOwnedException();
        }
        return toResponse(e);
    }

    @PostMapping
    public ResponseEntity<BlueprintResponse> create(@RequestBody @Valid BlueprintRequest request,
                                                    @AuthenticationPrincipal String promoterId) {
        ContractBlueprintEntity e = new ContractBlueprintEntity();
        e.setId(UUID.randomUUID());
        e.setPromoterId(UUID.fromString(promoterId));
        e.setCreatedAt(Instant.now());
        return ResponseEntity.status(201).body(toResponse(apply(e, request)));
    }

    @PutMapping("/{id}")
    public BlueprintResponse update(@PathVariable UUID id, @RequestBody @Valid BlueprintRequest request,
                                    @AuthenticationPrincipal String promoterId) {
        return toResponse(apply(own(id, promoterId), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal String promoterId) {
        repository.delete(own(id, promoterId));
        return ResponseEntity.noContent().build();
    }

    private ContractBlueprintEntity find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ClauseTemplateNotFoundException(id.toString()));
    }

    /** Las de sistema no son de nadie: no se cambian ni se borran. */
    private ContractBlueprintEntity own(UUID id, String promoterId) {
        ContractBlueprintEntity e = find(id);
        if (!UUID.fromString(promoterId).equals(e.getPromoterId())) {
            throw new ClauseTemplateNotOwnedException();
        }
        return e;
    }

    private ContractBlueprintEntity apply(ContractBlueprintEntity e, BlueprintRequest r) {
        if (r.layout() != null) linkGuard.requireOwnLogo(r.layout().logoId(), e.getPromoterId());
        e.setType(r.type());
        e.setName(r.name().trim());
        e.setClauses(write(r.clauses() == null ? List.of() : r.clauses()));
        e.setPaymentTerms(write(r.paymentTerms() == null ? List.of() : r.paymentTerms()));
        e.setJurisdiction(r.jurisdiction() == null || r.jurisdiction().isBlank() ? null : r.jurisdiction().trim());
        e.setLayout(r.layout() == null ? null : write(r.layout()));
        e.setUpdatedAt(Instant.now());
        return repository.save(e);
    }

    private BlueprintResponse toResponse(ContractBlueprintEntity e) {
        try {
            return new BlueprintResponse(e.getId(), e.getType(), e.getName(), e.getPromoterId() == null,
                    json.readValue(e.getClauses(), new TypeReference<>() {}),
                    json.readValue(e.getPaymentTerms() == null ? "[]" : e.getPaymentTerms(), new TypeReference<>() {}),
                    e.getJurisdiction(),
                    e.getLayout() == null ? null : json.readValue(e.getLayout(), ContractLayout.class));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Plantilla ilegible: " + e.getId(), ex);
        }
    }

    private String write(Object value) {
        try {
            return json.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo guardar la plantilla", e);
        }
    }
}
