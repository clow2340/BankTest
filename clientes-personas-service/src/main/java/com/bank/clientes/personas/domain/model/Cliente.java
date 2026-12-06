package com.bank.clientes.personas.domain.model;

public class Cliente extends Persona {

    private final Long clienteId;
    private final String contrasenaHash;
    private final boolean estado;

    public Cliente(
            Long clienteId,
            String nombre,
            String genero,
            int edad,
            String identificacion,
            String direccion,
            String telefono,
            String contrasenaHash,
            boolean estado) {
        super(nombre, genero, edad, identificacion, direccion, telefono);

        if (contrasenaHash == null || contrasenaHash.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        this.clienteId = clienteId;
        this.contrasenaHash = contrasenaHash;
        this.estado = estado;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public boolean isEstado() {
        return estado;
    }
}
