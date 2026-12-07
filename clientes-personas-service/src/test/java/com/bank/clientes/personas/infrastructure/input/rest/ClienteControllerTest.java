package com.bank.clientes.personas.infrastructure.input.rest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import java.util.stream.StreamSupport;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClienteControllerTest {

    @ParameterizedTest
    @ValueSource(strings = {"\"30\"", "30.5", "null", "-1"})
    void rechazaEdadesInvalidas(String edad) throws Exception {
        var builder = HttpMessageConverters.forServer();
        new JsonRestConfiguration(JsonMapper.builder().build()).configureMessageConverters(builder);
        HttpMessageConverter<?>[] converters = StreamSupport.stream(builder.build().spliterator(), false)
                .toArray(HttpMessageConverter<?>[]::new);
        var mvc = MockMvcBuilders.standaloneSetup(new ClienteController(null, null, null, null))
                .setControllerAdvice(new ClienteExceptionHandler())
                .setMessageConverters(converters)
                .build();

        mvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Ana","genero":"Femenino","edad":%s,"identificacion":"123",
                                 "direccion":"Calle 1","telefono":"3000000000","contrasena":"demo"}
                                """.formatted(edad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }
}