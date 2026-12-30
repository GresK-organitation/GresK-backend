package com.gresk.modules.supplier.application.command;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierContact;

import java.util.Set;

public record RegisterSupplierCommand(String name, Set<SupplierCategory> specialties, SupplierContact contact, String serviceCity) {}
