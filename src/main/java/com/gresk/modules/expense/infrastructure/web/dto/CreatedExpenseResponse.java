package com.gresk.modules.expense.infrastructure.web.dto;

import java.util.UUID;

public record CreatedExpenseResponse(UUID id, ExpenseRegisterResponse register) {}
