package com.bank.clientes.personas.application.dto;

import com.bank.clientes.personas.domain.model.Cliente;

public record ClienteResponseDTO(
        Long clienteId,
        String nombre,
        String genero,
        int edad,
        String identificacion,
        String direccion,
        String telefono,
        boolean estado) {

    public static ClienteResponseDTO desde(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getClienteId(),
                cliente.getNombre(),
                cliente.getGenero(),
                cliente.getEdad(),
                cliente.getIdentificacion(),
                cliente.getDireccion(),
                cliente.getTelefono(),
                cliente.isEstado());
    }
}
