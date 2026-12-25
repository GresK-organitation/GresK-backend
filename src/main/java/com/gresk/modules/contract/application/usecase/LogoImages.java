package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.exception.InvalidLogoException;
import com.gresk.shared.domain.ContentSniffer;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/** Comprueba que un fichero sirve como logo. */
final class LogoImages {

    private static final int MAX_BYTES = 500 * 1024;
    /** Un PNG de pocos KB puede ocupar gigas al abrirlo: las medidas se miran antes de leer la imagen. */
    private static final int MAX_SIDE = 4000;

    private LogoImages() {}

    /** @return su tipo MIME */
    static String requireUsable(byte[] content) {
        if (content.length > MAX_BYTES) throw new InvalidLogoException("El logo no puede pesar más de 500 KB.");
        String type = ContentSniffer.matches("logo.png", content) ? "image/png"
                : ContentSniffer.matches("logo.jpg", content) ? "image/jpeg" : null;
        // Que además se pueda leer: así el PDF no falla más adelante por un fichero dañado
        if (type == null || !isReadable(content)) throw new InvalidLogoException("El logo tiene que ser una imagen PNG o JPG.");
        return type;
    }

    private static boolean isReadable(byte[] content) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) return false;
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                if (reader.getWidth(0) > MAX_SIDE || reader.getHeight(0) > MAX_SIDE) {
                    throw new InvalidLogoException("El logo no puede medir más de " + MAX_SIDE + " píxeles de lado.");
                }
                return reader.read(0) != null;
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            return false;
        }
    }
}
