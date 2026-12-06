package com.bank.cuentas.movimientos.infrastructure.input.rest;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReporteControllerTest {
    @Test
    void devuelveElMotivoDelRechazoCuandoFaltaLaFechaFin() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new ReporteController(null)).build();

        mvc.perform(get("/reportes")
                        .param("clienteId", "1")
                        .param("fechaInicio", "2026-12-06"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La fecha de fin (fechaFin) es obligatoria"));
    }


    @Test
    void devuelveElMotivoDelRechazoCuandoElRangoEstaInvertido() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new ReporteController(null)).build();

        mvc.perform(get("/reportes")
                        .param("clienteId", "1")
                        .param("fechaInicio", "2026-12-06")
                        .param("fechaFin", "2026-12-05"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("La fecha de fin debe ser igual o posterior a la fecha de inicio"));
    }
}
