package com.gresk.shared.infrastructure.web;

import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.exception.InvalidFileException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileUploadsTest {

    private static final int MB = 1024 * 1024;

    @Test
    void conservaNombreTipoYContenido() {
        byte[] png = png(20);
        FileUpload upload = FileUploads.photo(new MockMultipartFile("file", "foto.png", "image/png", png));

        assertThat(upload.filename()).isEqualTo("foto.png");
        assertThat(upload.contentType()).isEqualTo("image/png");
        assertThat(upload.content()).isEqualTo(png);
    }

    @Test
    void unFicheroOpcionalQueNoLlegaEsNull() {
        assertThat(FileUploads.profileImage(null)).isNull();
        assertThat(FileUploads.document(null)).isNull();
    }

    @Test
    void unFicheroVacioLlegaVacioParaQueLoRechaceElAlmacenamiento() {
        assertThat(FileUploads.photo(new MockMultipartFile("file", new byte[0])).isEmpty()).isTrue();
    }

    @Test
    void siNoSePuedeLeerSePideVolverASubirlo() {
        var broken = new MockMultipartFile("file", new byte[]{1}) {
            @Override public byte[] getBytes() throws IOException { throw new IOException("disco"); }
        };
        assertThatThrownBy(() -> FileUploads.photo(broken)).isInstanceOf(InvalidFileException.class);
    }

    @Test
    void unHtmlConNombreYTipoDeImagenNoEsUnaImagen() {
        var fake = new MockMultipartFile("file", "foto.png", "image/png", "<html><script>x</script></html>".getBytes());

        assertThatThrownBy(() -> FileUploads.profileImage(fake)).isInstanceOf(InvalidFileException.class);
        assertThatThrownBy(() -> FileUploads.video(fake)).isInstanceOf(InvalidFileException.class);
        assertThatThrownBy(() -> FileUploads.document(fake)).isInstanceOf(InvalidFileException.class);
    }

    @Test
    void unAvatarAdmiteCincoMegasYUnCartelDiez() {
        assertThatNoException().isThrownBy(() -> FileUploads.profileImage(image(5 * MB)));
        assertThatThrownBy(() -> FileUploads.profileImage(image(5 * MB + 1))).isInstanceOf(MaxUploadSizeExceededException.class);
        assertThatNoException().isThrownBy(() -> FileUploads.coverImage(image(10 * MB)));
        assertThatThrownBy(() -> FileUploads.coverImage(image(10 * MB + 1))).isInstanceOf(MaxUploadSizeExceededException.class);
    }

    private static MockMultipartFile image(int size) {
        return new MockMultipartFile("file", "foto.png", "image/png", png(size));
    }

    private static byte[] png(int size) {
        byte[] content = new byte[size];
        System.arraycopy(new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A}, 0, content, 0, 8);
        return content;
    }
}
