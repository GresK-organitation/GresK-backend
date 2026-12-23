package com.gresk.modules.artist.infrastructure.persistence.entity.metrics;

import com.gresk.modules.artist.domain.model.metrics.TractionSource;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CityAudienceEmbeddable {

    @Column(length = 150, nullable = false)
    private String city;

    @Column(length = 150, nullable = false)
    private String country;

    @Column(name = "audience_score")
    private Integer audienceScore;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private TractionSource source;
}
