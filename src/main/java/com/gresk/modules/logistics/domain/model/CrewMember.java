package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import lombok.Getter;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Una persona del equipo de la promotora (tour manager, técnicos, chóferes), con sus documentos para viajar. Datos personales. */
@Getter
public final class CrewMember {

    private final CrewMemberId id;
    private final PromoterId promoterId;
    private CrewProfile profile;
    /** Uno de cada tipo como mucho. */
    private List<IdentityDocument> documents;
    private boolean active;
    private final Instant createdAt;
    private Instant updatedAt;

    private CrewMember(CrewMemberId id, PromoterId promoterId, CrewProfile profile, List<IdentityDocument> documents, boolean active,
                       Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.profile = profile;
        this.documents = List.copyOf(documents);
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static CrewMember create(PromoterId promoterId, CrewProfile profile) {
        Instant now = Instant.now();
        return new CrewMember(CrewMemberId.generate(), promoterId, profile, List.of(), true, now, now);
    }

    public static CrewMember reconstitute(CrewMemberId id, PromoterId promoterId, CrewProfile profile, List<IdentityDocument> documents,
                                          boolean active, Instant createdAt, Instant updatedAt) {
        return new CrewMember(id, promoterId, profile, documents, active, createdAt, updatedAt);
    }

    /** @param renewed sustituyen a los de su mismo tipo; los demás se conservan */
    public void update(CrewProfile changed, List<IdentityDocument> renewed) {
        profile = changed;
        Map<IdentityDocumentType, IdentityDocument> byType = new LinkedHashMap<>();
        for (IdentityDocument document : documents) byType.put(document.type(), document);
        for (IdentityDocument document : renewed) byType.put(document.type(), document);
        documents = List.copyOf(byType.values());
        updatedAt = Instant.now();
    }

    public void deactivate() {
        active = false;
        updatedAt = Instant.now();
    }
}
