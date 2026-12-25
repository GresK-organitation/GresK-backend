package com.gresk.modules.contract.application.dto;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.Logo;

/**
 * Un contrato y lo que hace falta, además, para enseñarlo.
 *
 * @param artistName {@code null} si no tiene artista
 * @param logo       {@code null} si no lleva
 */
public record ContractWithLook(Contract contract, String artistName, Logo logo) {}
