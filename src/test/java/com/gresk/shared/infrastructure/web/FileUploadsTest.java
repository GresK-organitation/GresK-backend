package com.gresk.shared.infrastructure.web;

import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.exception.InvalidFileException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileUploadsTest {

    @Test
    void conservaNombreTipoYContenido() {
        FileUpload upload = FileUploads.from(new MockMultipartFile("file", "foto.png", "image/png", new byte[]{1, 2}));

        assertThat(upload.filename()).isEqualTo("foto.png");
        assertThat(upload.contentType()).isEqualTo("image/png");
        assertThat(upload.content()).containsExactly(1, 2);
        assertThat(upload.size()).isEqualTo(2);
    }

    @Test
    void unFicheroOpcionalQueNoLlegaEsNull() {
        assertThat(FileUploads.from(null)).isNull();
    }

    @Test
    void unFicheroVacioLlegaVacioParaQueLoRechaceElAlmacenamiento() {
        assertThat(FileUploads.from(new MockMultipartFile("file", new byte[0])).isEmpty()).isTrue();
    }

    @Test
    void siNoSePuedeLeerSePideVolverASubirlo() {
        var broken = new MockMultipartFile("file", new byte[]{1}) {
            @Override public byte[] getBytes() throws IOException { throw new IOException("disco"); }
        };
        assertThatThrownBy(() -> FileUploads.from(broken)).isInstanceOf(InvalidFileException.class);
    }
}
