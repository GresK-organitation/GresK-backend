package com.gresk.modules.supplier.domain.model.valueobject;

/** Con quién se habla y cómo. Datos personales. Cualquiera de los tres puede faltar. */
public record SupplierContact(String name, String email, String phone) {

    public static final SupplierContact NONE = new SupplierContact(null, null, null);

    public SupplierContact {
        name = blankToNull(name);
        email = blankToNull(email);
        phone = blankToNull(phone);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
