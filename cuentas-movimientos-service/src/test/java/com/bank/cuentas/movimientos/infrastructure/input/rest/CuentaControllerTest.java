package com.bank.cuentas.movimientos.infrastructure.input.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import java.util.stream.StreamSupport;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CuentaControllerTest {

    private MockMvc mvcConJsonEstricto() {
        var builder = HttpMessageConverters.forServer();
        new JsonRestConfiguration(JsonMapper.builder().build()).configureMessageConverters(builder);
        HttpMessageConverter<?>[] converters = StreamSupport.stream(builder.build().spliterator(), false)
                .toArray(HttpMessageConverter<?>[]::new);
        return MockMvcBuilders.standaloneSetup(new CuentaController(null, null, null))
                .setControllerAdvice(new ValidacionRestExceptionHandler())
                .setMessageConverters(converters)
                .build();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"numeroCuenta\":123,\"tipoCuenta\":\"AHORROS\",\"saldoInicial\":1,\"clienteId\":1}",
            "{\"numeroCuenta\":\"123\",\"tipoCuenta\":0,\"saldoInicial\":1,\"clienteId\":1}",
            "{\"numeroCuenta\":\"123\",\"tipoCuenta\":\"AHORROS\",\"saldoInicial\":\"1\",\"clienteId\":1}",
            "{\"numeroCuenta\":\"123\",\"tipoCuenta\":\"AHORROS\",\"saldoInicial\":1,\"clienteId\":1.5}",
            "{\"numeroCuenta\":\"123\",\"tipoCuenta\":\"AHORROS\",\"saldoInicial\":1,\"clienteId\":1,\"extra\":true}",
            "{\"numeroCuenta\":\"123\",\"tipoCuenta\":\"AHORROS\",\"saldoInicial\":1,\"clienteId\":1,\"clienteId\":2}",
            "{\"numeroCuenta\":\"123\",\"tipoCuenta\":\"AHORROS\",\"saldoInicial\":1,\"clienteId\":1} {}",
            "{\"numeroCuenta\":\"123\\n456\",\"tipoCuenta\":\"AHORROS\",\"saldoInicial\":1,\"clienteId\":1}"
    })
    void rechazaCamposJsonInvalidos(String cuerpo) throws Exception {
        mvcConJsonEstricto().perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    void rechazaUnNumeroDeCuentaQueSuperaLaLongitudPermitida() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new CuentaController(null, null, null))
                .setControllerAdvice(new ValidacionRestExceptionHandler())
                .build();

        mvc.perform(get("/cuentas/{numeroCuenta}", "1".repeat(51)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    void devuelveElMotivoDelRechazoCuandoElSaldoInicialEsNegativo() throws Exception {
        mvcConJsonEstricto().perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numeroCuenta":"12345","tipoCuenta":"AHORROS","saldoInicial":-1,"clienteId":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("saldoInicial: El saldo inicial no puede ser negativo"));
    }
}
