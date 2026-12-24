package com.gresk.shared.domain.valueobject;

import com.gresk.shared.domain.exception.DomainException;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Las reglas de los datos que comparten varios módulos. */
class CommonValuesTest {

    @Test
    void name_quitaEspaciosYTieneEntre2Y100Letras() {
        assertThat(Name.of("  Ana ").value()).isEqualTo("Ana");
        assertCode(() -> Name.of(" "), "INVALID_NAME");
        assertCode(() -> Name.of("A"), "INVALID_NAME");
        assertCode(() -> Name.of("a".repeat(101)), "INVALID_NAME");
    }

    @Test
    void city_noPuedeEstarVacia_yNoDistingueMayusculas() {
        assertThat(City.of(" Bilbao ").isSameAs(City.of("BILBAO"))).isTrue();
        assertCode(() -> City.of("  "), "INVALID_CITY");
    }

    @Test
    void description_puedeEstarVacia_peroNoPasarDe600Letras() {
        assertThat(Description.of(null).optionalValue()).isEmpty();
        assertThat(Description.of(" Sala pequeña ").optionalValue()).contains("Sala pequeña");
        assertCode(() -> Description.of("a".repeat(601)), "INVALID_DESCRIPTION");
    }

    @Test
    void identityDocument_pideTipoNumeroYPais() {
        LocalDate expiry = LocalDate.of(2030, 1, 1);
        IdentityDocumentType type = IdentityDocumentType.values()[0];
        assertThat(IdentityDocument.of(type, " X1 ", " ES ", expiry)).isEqualTo(new IdentityDocument(type, "X1", "ES", expiry));
        assertCode(() -> IdentityDocument.of(null, "X1", "ES", expiry), "INVALID_IDENTITY_DOCUMENT");
        assertCode(() -> IdentityDocument.of(type, " ", "ES", expiry), "INVALID_IDENTITY_DOCUMENT");
        assertCode(() -> IdentityDocument.of(type, "X1", null, null), "INVALID_IDENTITY_DOCUMENT");
    }

    private static void assertCode(ThrowingCallable action, String code) {
        assertThat(catchThrowableOfType(DomainException.class, action).getCode()).isEqualTo(code);
    }
}
