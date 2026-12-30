package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

/** Los datos de empresa de cada promotora: quién es en sus contratos y con qué marca. */
public interface CompanyProfileRepository {

    /** Vacío si no los ha rellenado. */
    Optional<ContractParty> findProfile(PromoterId promoterId);

    void saveProfile(PromoterId promoterId, ContractParty profile);

    /** {@link CompanyBranding#none()} si no la ha elegido. */
    CompanyBranding findBranding(PromoterId promoterId);

    void saveBranding(PromoterId promoterId, CompanyBranding branding);
}
