package com.gresk.modules.rider.application.dto;

import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistChanges;

/** El checklist de un concierto y en qué ha cambiado su rider desde entonces. */
public record ChecklistReview(EventRiderChecklist checklist, ChecklistChanges changes) {}
