package com.gresk.modules.expense.domain.model.valueobject;

import java.util.UUID;

/**
 * La factura de un gasto. O se ha subido ({@code key}) o llegó en un correo ({@code emailAttachmentId}).
 *
 * @param key dónde está guardado el fichero subido
 */
public record ExpenseDocument(String key, String name, UUID emailAttachmentId) {

    public static ExpenseDocument uploaded(String key, String name) {
        return new ExpenseDocument(key, name, null);
    }

    public static ExpenseDocument received(UUID emailAttachmentId, String name) {
        return new ExpenseDocument(null, name, emailAttachmentId);
    }
}
