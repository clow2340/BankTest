package com.bank.cuentas.movimientos.infrastructure.input.rest;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CuentaControllerTest {

    @Test
    void devuelveElMotivoDelRechazoCuandoElSaldoInicialEsNegativo() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new CuentaController(null, null, null)).build();

        mvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"12345","tipoCuenta":"AHORROS","saldoInicial":-1,"clienteId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("saldoInicial: El saldo inicial no puede ser negativo"));
    }
}
