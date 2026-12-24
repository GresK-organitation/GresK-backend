package com.gresk.modules.contract.domain.model;

import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContractTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID ID = UUID.randomUUID();

    private static Map<ContractStatus, Consumer<Contract>> moves() {
        return Map.of(ContractStatus.SENT, Contract::send, ContractStatus.DELIVERED, Contract::markDelivered, ContractStatus.SIGNED, Contract::sign,
                ContractStatus.VOIDED, Contract::voidSignature, ContractStatus.ARCHIVED, Contract::archive, ContractStatus.CANCELLED, Contract::cancel,
                ContractStatus.DRAFT, Contract::reopen);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "DRAFT     | SENT CANCELLED",
            "SENT      | DELIVERED SIGNED VOIDED CANCELLED DRAFT",
            "DELIVERED | SIGNED VOIDED CANCELLED DRAFT",
            "SIGNED    | ARCHIVED",
            "ARCHIVED  | ''",
            "CANCELLED | ''",
            "VOIDED    | ''"})
    void desdeCadaEstado_soloSePasaALosQueToca(ContractStatus from, String allowed) {
        for (var move : moves().entrySet()) {
            Contract contract = Contracts.in(from);
            if (List.of(allowed.split(" ")).contains(move.getKey().name())) {
                move.getValue().accept(contract);
                assertThat(contract.getStatus()).isEqualTo(move.getKey());
                assertThat(contract.getUpdatedAt()).isAfter(Instant.EPOCH);
            } else {
                assertThatThrownBy(() -> move.getValue().accept(contract)).as("%s a %s", from, move.getKey())
                        .isInstanceOf(InvalidContractStatusTransitionException.class).hasMessageContaining(from.label());
                assertThat(contract.getStatus()).isEqualTo(from);
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = ContractStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "DRAFT")
    void fueraDelBorrador_elContenidoNoCambia(ContractStatus status) {
        Contract contract = Contracts.in(status);
        ContractTerms terms = contract.getTerms();
        assertThatThrownBy(() -> contract.edit(Contracts.empty())).isInstanceOf(InvalidContractStatusTransitionException.class);
        assertThatThrownBy(() -> contract.design(null)).isInstanceOf(InvalidContractStatusTransitionException.class);
        assertThatThrownBy(() -> contract.link(ContractLinks.none())).isInstanceOf(InvalidContractStatusTransitionException.class);
        assertThat(contract.getTerms()).isSameAs(terms);
        contract.assign(ContractLinks.none().toShow(ID, null));
        assertThat(contract.getLinks().showId()).isEqualTo(ID);
    }

    @Test
    void unBorrador_seEditaSeVinculaYSeCopia() {
        Contract contract = Contracts.draft(PROMOTER, Contracts.empty(), ContractLinks.none());
        contract.edit(Contracts.terms());
        contract.design(null);
        contract.link(ContractLinks.none().toShow(ID, null).with(ID, ID));
        contract.generateShareToken();
        contract.send();
        contract.sign();
        contract.attachSignedPdf(contract.newSignedPdfKey());

        Contract copy = contract.copy("GRK-2026-002");
        assertThat(copy.getId()).isNotEqualTo(contract.getId());
        assertThat(copy.getReferenceNumber()).isEqualTo("GRK-2026-002");
        assertThat(copy.getStatus()).isEqualTo(ContractStatus.DRAFT);
        assertThat(copy.getTerms()).isEqualTo(contract.getTerms());
        assertThat(copy.getLinks()).isEqualTo(contract.getLinks());
        assertThat(copy.getShareToken()).isNull();
        assertThat(copy.hasSignedPdf()).isFalse();
        assertThat(copy.getVersionNumber()).isEqualTo(1);
    }

    @Test
    void elPdfFirmado_seSubeCuandoSeEsperaLaFirmaODespues() {
        for (ContractStatus status : ContractStatus.values()) {
            Contract contract = Contracts.in(status);
            boolean accepts = status.isPendingSignature() || status.hasSignature();
            if (accepts) contract.requireAcceptsSignedPdf();
            else assertThatThrownBy(contract::requireAcceptsSignedPdf).isInstanceOf(InvalidContractStatusTransitionException.class);
        }
        assertThatThrownBy(() -> Contracts.sent(PROMOTER).attachSignedPdf("x")).isInstanceOf(InvalidContractStatusTransitionException.class);

        Contract signed = Contracts.signed(PROMOTER);
        String key = signed.newSignedPdfKey();
        assertThat(key).startsWith("signed-contracts/" + PROMOTER + "/" + signed.getId()).endsWith(".pdf").isNotEqualTo(signed.newSignedPdfKey());
        signed.attachSignedPdf("identificador-antiguo");
        assertThat(signed.hasSignedPdf()).as("no es de ningún fichero").isFalse();
        signed.attachSignedPdf(key);
        assertThat(signed.hasSignedPdf()).isTrue();
    }

    @Test
    void elEnlacePublico_esElMismoHastaQueSeRevoca() {
        Contract contract = Contracts.draft(PROMOTER);
        String token = contract.generateShareToken();
        assertThat(contract.generateShareToken()).isEqualTo(token);
        contract.revokeShareToken();
        assertThat(contract.getShareToken()).isNull();
        assertThat(contract.generateShareToken()).isNotEqualTo(token);
        assertThat(Stream.of(ContractStatus.values()).filter(ContractStatus::isPublic))
                .containsExactly(ContractStatus.SENT, ContractStatus.DELIVERED, ContractStatus.SIGNED, ContractStatus.ARCHIVED);
        assertThat(Stream.of(ContractStatus.values()).filter(ContractStatus::isWithdrawn))
                .containsExactly(ContractStatus.CANCELLED, ContractStatus.VOIDED);
    }

    @Test
    void unaVersion_guardaComoEstabaAunqueElContratoCambieDespues() {
        Contract contract = Contracts.draft(PROMOTER);
        ContractVersion version = contract.saveVersion("Primera", "ana");
        contract.edit(Contracts.empty());
        assertThat(version.getTerms()).isEqualTo(Contracts.terms());
        assertThat(version.getContractId()).isEqualTo(contract.getId());
        assertThat(version.getVersionNumber()).isEqualTo(2).isEqualTo(contract.getVersionNumber());
        assertThat(version.getStatus()).isEqualTo(ContractVersionStatus.CURRENT);
        version.supersede();
        assertThat(version.getStatus()).isEqualTo(ContractVersionStatus.SUPERSEDED);
        assertThat(contract.saveVersion(null, "ana").getVersionNumber()).isEqualTo(3);
    }
}
