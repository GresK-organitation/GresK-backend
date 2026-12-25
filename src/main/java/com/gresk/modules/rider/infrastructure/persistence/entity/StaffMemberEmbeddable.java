package com.gresk.modules.rider.infrastructure.persistence.entity;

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
public class StaffMemberEmbeddable {

    @Column(nullable = false, length = 100) private String role;
    @Column(nullable = false, length = 100) private String name;
    @Column(nullable = false) private int position;
}
