package com.gresk.modules.contract.domain.model.valueobject;

/** Una cláusula tal como quedó en el contrato, con sus datos entre corchetes sin sustituir. */
public record ContractClause(int order, String title, String content) {}
