package com.gresk.modules.contract.application.dto;

import com.gresk.modules.contract.domain.model.Contract;

public record ContractPdf(Contract contract, byte[] content) {}
