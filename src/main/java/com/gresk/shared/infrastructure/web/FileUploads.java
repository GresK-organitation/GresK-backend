package com.gresk.shared.infrastructure.web;

import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.exception.InvalidFileException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/** Convierte el fichero de Spring en el del dominio; solo se usa en los controllers. */
public final class FileUploads {

    private FileUploads() {}

    /** {@code null} si la petición no trae el fichero opcional. */
    public static FileUpload from(MultipartFile file) {
        if (file == null) return null;
        try {
            return new FileUpload(file.getOriginalFilename(), file.getContentType(), file.getBytes());
        } catch (IOException e) {
            throw new InvalidFileException("No se pudo leer el archivo. Vuelve a subirlo.");
        }
    }
}
