package com.bank.clientes.personas.infrastructure.config;

import com.bank.clientes.personas.application.port.out.ClienteEventoOutbox;
import com.bank.clientes.personas.application.port.out.PasswordHasher;
import com.bank.clientes.personas.application.usecase.ActualizarClienteService;
import com.bank.clientes.personas.application.usecase.ConsultarClienteService;
import com.bank.clientes.personas.application.usecase.CrearClienteService;
import com.bank.clientes.personas.application.usecase.CrearClienteUseCase;
import com.bank.clientes.personas.application.usecase.EliminarClienteService;
import com.bank.clientes.personas.domain.port.ClienteRepository;
import com.bank.clientes.personas.infrastructure.security.BCryptPasswordHasher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class ClienteUseCaseConfiguration {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public PasswordHasher passwordHasher(BCryptPasswordEncoder passwordEncoder) {
        return new BCryptPasswordHasher(passwordEncoder);
    }

    @Bean
    public CrearClienteUseCase crearClienteUseCase(
            ClienteRepository clienteRepository,
            PasswordHasher passwordHasher,
            ClienteEventoOutbox clienteEventoOutbox) {
        return new CrearClienteService(
                clienteRepository, passwordHasher, clienteEventoOutbox);
    }

    @Bean
    public ConsultarClienteService consultarClienteService(
            ClienteRepository clienteRepository) {
        return new ConsultarClienteService(clienteRepository);
    }

    @Bean
    public ActualizarClienteService actualizarClienteService(
            ClienteRepository clienteRepository,
            ClienteEventoOutbox clienteEventoOutbox) {
        return new ActualizarClienteService(clienteRepository, clienteEventoOutbox);
    }

    @Bean
    public EliminarClienteService eliminarClienteService(
            ClienteRepository clienteRepository,
            ClienteEventoOutbox clienteEventoOutbox) {
        return new EliminarClienteService(clienteRepository, clienteEventoOutbox);
    }

}
