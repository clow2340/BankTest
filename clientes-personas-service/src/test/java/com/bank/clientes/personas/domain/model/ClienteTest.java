package com.bank.clientes.personas.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClienteTest {

    @Test
    void debeCrearClienteConSusDatosYHeredarDePersona() {
        Cliente cliente = new Cliente(
                1L,
                "Juan Pérez",
                "Masculino",
                30,
                "123456789",
                "Calle 10",
                "3001234567",
                "hash-seguro",
                true);

        assertEquals(1L, cliente.getClienteId());
        assertEquals("Juan Pérez", cliente.getNombre());
        assertEquals("123456789", cliente.getIdentificacion());
        assertTrue(cliente.isEstado());
    }

    @Test
    void debeRechazarUnaContrasenaHashVacia() {
        assertThrows(IllegalArgumentException.class, () -> new Cliente(
                null,
                "Juan Pérez",
                "Masculino",
                30,
                "123456789",
                "Calle 10",
                "3001234567",
                " ",
                true));
    }

    @Test
    void debeRechazarUnaEdadNegativa() {
        assertThrows(IllegalArgumentException.class, () -> new Cliente(
                null,
                "Juan Pérez",
                "Masculino",
                -1,
                "123456789",
                "Calle 10",
                "3001234567",
                "hash-seguro",
                true));
    }
}
