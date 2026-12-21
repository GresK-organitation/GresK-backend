package com.gresk.shared.domain.exception;

public class VideoStorageException extends DomainException {
    public VideoStorageException(String message) {
        super(ErrorCategory.EXTERNAL_SERVICE, "VIDEO_STORAGE_FAILED", message);
    }

    public VideoStorageException(String message, Throwable cause) {
        super(ErrorCategory.EXTERNAL_SERVICE, "VIDEO_STORAGE_FAILED", message, cause);
    }
}
