package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class CrewMemberDocumentEmbeddable {

    @Enumerated(EnumType.STRING)
    @Column(name = "doc_type", nullable = false, length = 20)
    private IdentityDocumentType type;

    @Column(name = "document_number", nullable = false, length = 100) private String documentNumber;
    @Column(name = "issuing_country", nullable = false, length = 100) private String issuingCountry;
    @Column(name = "expiry_date") private LocalDate expiryDate;
}
