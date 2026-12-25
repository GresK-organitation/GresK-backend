package com.gresk.modules.contract.domain.service;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.Contracts;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ContractTokensTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final String ALL = "[Tu empresa]|[NIF de tu empresa]|[Contraparte]|[NIF de la contraparte]|[Artista]|[Recinto]|[Fecha de la actuación]"
            + "|[Hora]|[Duración]|[Caché]|[Ciudad de firma]|[Jurisdicción]";

    @Test
    void sustituyeTodosLosDatos() {
        String resolved = ContractTokens.resolve(ALL, Contracts.draft(PROMOTER), "Banda");
        assertThat(resolved.replace('\u00a0', ' ')).isEqualTo("Mi Promotora SL|B1|Agencia Sur|X9|Banda|Sala Apolo|1 de mayo de 2027|21:30|90 minutos|1.500,50 €|Girona|Barcelona");
    }

    @Test
    void loQueFalta_quedaComoUnHueco_yElRestoNoSeToca() {
        Contract empty = Contracts.draft(PROMOTER, Contracts.empty(), ContractLinks.none());
        assertThat(ContractTokens.resolve(ALL, empty, null).split("\\|")).hasSize(12).containsOnly("________");
        assertThat(ContractTokens.resolve("[Otra cosa]", empty, null)).isEqualTo("[Otra cosa]");
        assertThat(ContractTokens.resolve("Sin datos", empty, null)).isEqualTo("Sin datos");
        assertThat(ContractTokens.resolve(null, empty, null)).isNull();
    }

    @Test
    void sinArtistaVinculado_valeElNombreDeLaContraparte() {
        assertThat(ContractTokens.resolve("[Artista]", Contracts.draft(PROMOTER), null)).isEqualTo("Agencia Sur");
    }
}
