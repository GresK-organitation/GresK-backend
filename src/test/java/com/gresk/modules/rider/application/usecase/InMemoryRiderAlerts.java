package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.domain.model.AlertId;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.domain.port.out.RiderAlertRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class InMemoryRiderAlerts implements RiderAlertRepository {

    private final Map<AlertId, RiderAlert> saved = new LinkedHashMap<>();

    @Override
    public RiderAlert save(RiderAlert alert) {
        saved.put(alert.getId(), alert);
        return alert;
    }

    @Override
    public Optional<RiderAlert> findByIdAndPromoter(AlertId id, PromoterId promoterId) {
        return Optional.ofNullable(saved.get(id)).filter(alert -> alert.getPromoterId().equals(promoterId));
    }

    @Override
    public PageResult<RiderAlert> findUnread(PromoterId promoterId, PageQuery page) {
        List<RiderAlert> unread = saved.values().stream().filter(alert -> alert.getPromoterId().equals(promoterId) && !alert.isRead()).toList();
        return new PageResult<>(unread, page, unread.size());
    }
}
