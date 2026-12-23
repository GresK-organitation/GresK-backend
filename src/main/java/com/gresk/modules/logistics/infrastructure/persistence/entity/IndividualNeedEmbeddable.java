package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.modules.logistics.domain.model.valueobject.NeedType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class IndividualNeedEmbeddable {

    @Enumerated(EnumType.STRING)
    @Column(name = "need_type", nullable = false, length = 20)
    private NeedType type;

    @Column(name = "need_description", nullable = false, columnDefinition = "TEXT") private String description;
    @Column(nullable = false) private int position;
}
