package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;
import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult;
import com.gresk.modules.email.domain.model.valueobject.ProcessingFailure;

/**
 * Lo que se ha podido sacar de un correo.
 *
 * @param result  si algo falló, solo la clasificación de las capas baratas; null si ni eso
 * @param failure null si ha ido bien
 */
record EmailAnalysis(EmailProcessingResult result, ProcessingFailure failure) {

    static EmailAnalysis complete(EmailProcessingResult result) {
        return new EmailAnalysis(result, null);
    }

    static EmailAnalysis incomplete(ClassificationResult best, ProcessingFailure failure) {
        return new EmailAnalysis(best.confidence() > 0 ? EmailProcessingResult.classificationOnly(best) : null, failure);
    }

    boolean failed() {
        return failure != null;
    }
}
