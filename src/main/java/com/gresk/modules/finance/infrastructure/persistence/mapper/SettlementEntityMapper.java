package com.gresk.modules.finance.infrastructure.persistence.mapper;

import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.modules.finance.domain.model.SettlementId;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.modules.finance.infrastructure.persistence.entity.SettlementEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

@Component
public class SettlementEntityMapper {

    public Settlement toDomain(SettlementEntity entity) {
        String currency = entity.getCurrency();
        SettlementBreakdown breakdown = new SettlementBreakdown(entity.getDealType(), Money.of(entity.getGrossBoxOffice(), currency),
                entity.getTicketVatRate(), Money.of(entity.getVatDeducted(), currency), Money.of(entity.getTicketingCommissionDeducted(), currency),
                Money.of(entity.getNetBoxOffice(), currency),
                Amounts.toMoney(entity.getGuaranteedComponent(), currency), Amounts.toMoney(entity.getPercentageComponent(), currency),
                Money.of(entity.getArtistPayable(), currency));
        return Settlement.reconstitute(new SettlementId(entity.getId()), new SettlementAgreementId(entity.getAgreementId()),
                new EventId(entity.getEventId()), PromoterId.of(entity.getPromoterId()), entity.getStatus(), breakdown, entity.getCalculatedAt(),
                entity.getApprovedAt());
    }

    public SettlementEntity toEntity(Settlement settlement) {
        SettlementBreakdown breakdown = settlement.getBreakdown();
        return SettlementEntity.builder()
                .id(settlement.getId().value()).promoterId(settlement.getPromoterId().value()).eventId(settlement.getEventId().value())
                .agreementId(settlement.getAgreementId().value()).dealType(breakdown.dealType()).currency(breakdown.artistPayable().currency())
                .grossBoxOffice(breakdown.grossBoxOffice().amount()).netBoxOffice(breakdown.netBoxOffice().amount())
                .ticketVatRate(breakdown.ticketVatRate()).vatDeducted(breakdown.vatDeducted().amount())
                .ticketingCommissionDeducted(breakdown.ticketingCommissionDeducted().amount())
                .guaranteedComponent(Amounts.toAmount(breakdown.guaranteedComponent())).percentageComponent(Amounts.toAmount(breakdown.percentageComponent()))
                .artistPayable(breakdown.artistPayable().amount()).status(settlement.getStatus()).calculatedAt(settlement.getCalculatedAt())
                .approvedAt(settlement.getApprovedAt()).build();
    }
}
