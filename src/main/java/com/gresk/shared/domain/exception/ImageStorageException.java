package com.gresk.shared.domain.exception;

/** El almacén de ficheros ha fallado al guardar o borrar. */
public class ImageStorageException extends DomainException {

    public ImageStorageException(String message, Throwable cause) {
        super(ErrorCategory.EXTERNAL_SERVICE, "IMAGE_STORAGE_FAILED", message, cause);
    }
}
