package com.gresk.modules.tastemaker.infrastructure.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class TastemakerFollowerId implements Serializable {

    private UUID tastemakerId;
    private UUID userId;
}
