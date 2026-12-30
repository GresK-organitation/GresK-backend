package com.gresk.modules.logistics.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EmergencyContactEmbeddable {

    @Column(name = "contact_name", nullable = false) private String name;
    @Column(name = "contact_role", length = 100) private String role;
    @Column(name = "contact_phone", nullable = false, length = 50) private String phone;
    @Column(name = "contact_notes", columnDefinition = "TEXT") private String notes;
    @Column(nullable = false) private int position;
}
