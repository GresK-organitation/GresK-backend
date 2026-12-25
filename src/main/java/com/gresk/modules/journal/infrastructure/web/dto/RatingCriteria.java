package com.gresk.modules.journal.infrastructure.web.dto;

import com.gresk.modules.journal.application.command.RatingCriterionInput;

import java.util.List;

final class RatingCriteria {

    private RatingCriteria() {}

    static List<RatingCriterionInput> toInputs(List<RatingCriterionRequest> criteria) {
        if (criteria == null) return List.of();
        return criteria.stream().map(criterion -> new RatingCriterionInput(criterion.label(), criterion.value())).toList();
    }
}
