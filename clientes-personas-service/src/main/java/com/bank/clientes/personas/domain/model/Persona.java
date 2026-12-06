package com.bank.clientes.personas.domain.model;

public class Persona {

    private final String nombre;
    private final String genero;
    private final int edad;
    private final String identificacion;
    private final String direccion;
    private final String telefono;

    public Persona(
            String nombre,
            String genero,
            int edad,
            String identificacion,
            String direccion,
            String telefono) {
        this.nombre = requireText(nombre, "El nombre es obligatorio");
        this.genero = requireText(genero, "El género es obligatorio");

        if (edad < 0) {
            throw new IllegalArgumentException("La edad no puede ser negativa");
        }
        this.edad = edad;

        this.identificacion = requireText(
                identificacion,
                "La identificación es obligatoria");
        this.direccion = requireText(direccion, "La dirección es obligatoria");
        this.telefono = requireText(telefono, "El teléfono es obligatorio");
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public String getGenero() {
        return genero;
    }

    public int getEdad() {
        return edad;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }
}
