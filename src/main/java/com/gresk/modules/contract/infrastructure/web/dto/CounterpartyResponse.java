package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.Counterparty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record CounterpartyResponse(@Schema(description = "El artista de su último contrato, o `null`") UUID artistId, PartyResponse party) {

    public static CounterpartyResponse of(Counterparty counterparty) {
        return new CounterpartyResponse(counterparty.artistId(), PartyResponse.of(counterparty.party()));
    }
}
