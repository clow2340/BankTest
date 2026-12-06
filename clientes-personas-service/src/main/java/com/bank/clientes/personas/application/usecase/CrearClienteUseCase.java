package com.bank.clientes.personas.application.usecase;

import com.bank.clientes.personas.application.dto.CrearClienteDTO;
import com.bank.clientes.personas.domain.model.Cliente;

public interface CrearClienteUseCase {

    Cliente ejecutar(CrearClienteDTO dto);
}
