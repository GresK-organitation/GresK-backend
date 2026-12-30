package com.gresk.modules.finance.infrastructure.persistence.mapper;

import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.modules.finance.domain.model.valueobject.DealTerms;
import com.gresk.modules.finance.domain.model.valueobject.SettlementArtist;
import com.gresk.modules.finance.infrastructure.persistence.entity.SettlementAgreementEntity;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

@Component
public class SettlementAgreementEntityMapper {

    public SettlementAgreement toDomain(SettlementAgreementEntity entity) {
        String currency = entity.getCurrency();
        DealTerms terms = new DealTerms(entity.getDealType(), Amounts.toMoney(entity.getGuaranteedAmount(), currency), entity.getArtistPercentage(),
                Amounts.toMoney(entity.getRevenueThreshold(), currency), entity.getPercentageBase());
        return SettlementAgreement.reconstitute(new SettlementAgreementId(entity.getId()), PromoterId.of(entity.getPromoterId()),
                ContractId.of(entity.getContractId()), new EventId(entity.getEventId()), terms,
                entity.getContractFee() == null ? Money.zero(currency) : Money.of(entity.getContractFee(), currency),
                new SettlementArtist(entity.getArtistName(), entity.getArtistTaxId(), entity.getArtistCountry(), entity.isArtistTaxResident()),
                entity.getCreatedAt(), entity.getStatus());
    }

    public SettlementAgreementEntity toEntity(SettlementAgreement agreement) {
        DealTerms terms = agreement.getTerms();
        SettlementArtist artist = agreement.getArtist();
        return SettlementAgreementEntity.builder()
                .id(agreement.getId().value()).promoterId(agreement.getPromoterId().value()).eventId(agreement.getEventId().value())
                .contractId(agreement.getContractId().value()).dealType(terms.type()).guaranteedAmount(Amounts.toAmount(terms.guaranteedAmount()))
                .artistPercentage(terms.artistPercentage()).revenueThreshold(Amounts.toAmount(terms.revenueThreshold()))
                .percentageBase(terms.percentageBase())
                .currency(agreement.getContractFee().currency()).contractFee(agreement.getContractFee().amount())
                .artistName(artist.name()).artistTaxId(artist.taxId()).artistCountry(artist.country()).artistTaxResident(artist.taxResident())
                .createdAt(agreement.getCreatedAt()).status(agreement.getStatus()).build();
    }
}
