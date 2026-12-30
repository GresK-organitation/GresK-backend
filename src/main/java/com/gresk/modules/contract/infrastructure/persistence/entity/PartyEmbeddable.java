package com.gresk.modules.contract.infrastructure.persistence.entity;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Una parte del contrato en las columnas de {@code contracts}. */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PartyEmbeddable {

    private String name;
    private String taxId;
    private String address;
    private String signatoryName;
    private String signatoryRole;
    private String email;
    private String country;
    private boolean taxResident;
}
