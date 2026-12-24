package com.gresk.shared.infrastructure.web;

import com.gresk.shared.domain.ContentSniffer;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.exception.InvalidFileException;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Convierte el fichero de Spring en el del dominio y comprueba su tamaño y que el contenido sea del tipo esperado,
 * sin fiarse del nombre ni del {@code Content-Type}. Solo se usa en los controllers.
 *
 * <p>Todos devuelven {@code null} si la petición no trae el fichero opcional, y uno vacío pasa tal cual: qué
 * hacer con él lo decide cada caso de uso. Fotos, vídeos y documentos tienen el
 * máximo general de {@code spring.servlet.multipart.max-file-size}.
 */
public final class FileUploads {

    private static final DataSize PROFILE_IMAGE_MAX = DataSize.ofMegabytes(5);
    private static final DataSize COVER_IMAGE_MAX = DataSize.ofMegabytes(10);

    private FileUploads() {}

    /** Avatar de un fan o logo de una promotora: hasta 5 MB. */
    public static FileUpload profileImage(MultipartFile file) {
        return photo(within(PROFILE_IMAGE_MAX, file));
    }

    /** Cartel de un evento o foto de un artista: hasta 10 MB. */
    public static FileUpload coverImage(MultipartFile file) {
        return photo(within(COVER_IMAGE_MAX, file));
    }

    public static FileUpload photo(MultipartFile file) {
        FileUpload upload = read(file);
        if (upload != null && !upload.isEmpty() && !ContentSniffer.isImage(upload.content())) {
            throw new InvalidFileException("El archivo no es una imagen. Sube un JPG, PNG, WebP, GIF, HEIC o AVIF.");
        }
        return upload;
    }

    public static FileUpload video(MultipartFile file) {
        FileUpload upload = read(file);
        if (upload != null && !upload.isEmpty() && !ContentSniffer.isVideo(upload.content())) {
            throw new InvalidFileException("El archivo no es un vídeo. Sube un MP4, MOV o WebM.");
        }
        return upload;
    }

    /** Documento, imagen o logotipo vectorial de un dosier: el contenido tiene que ser el de su extensión. */
    public static FileUpload document(MultipartFile file) {
        FileUpload upload = read(file);
        if (upload != null && !upload.isEmpty() && !ContentSniffer.matches(upload.filename(), upload.content())) {
            throw new InvalidFileException("Este tipo de archivo no se admite o su contenido no corresponde a la extensión.");
        }
        return upload;
    }

    /** Tal cual llega, para quien ya comprueba por su cuenta qué es y cuánto pesa. */
    public static FileUpload raw(MultipartFile file) {
        return read(file);
    }

    private static MultipartFile within(DataSize max, MultipartFile file) {
        if (file != null && file.getSize() > max.toBytes()) throw new MaxUploadSizeExceededException(max.toBytes());
        return file;
    }

    private static FileUpload read(MultipartFile file) {
        if (file == null) return null;
        try {
            return new FileUpload(file.getOriginalFilename(), file.getContentType(), file.getBytes());
        } catch (IOException e) {
            throw new InvalidFileException("No se pudo leer el archivo. Vuelve a subirlo.");
        }
    }
}
