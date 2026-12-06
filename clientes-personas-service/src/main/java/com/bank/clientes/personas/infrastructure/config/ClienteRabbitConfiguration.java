package com.bank.clientes.personas.infrastructure.config;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class ClienteRabbitConfiguration {

    public static final String EXCHANGE = "bank.clientes";
    public static final String QUEUE = "bank.cuentas.cliente-estado";
    public static final String ROUTING_KEY = "cliente.estado.v1";

    @Bean
    public Declarables topologiaClientes() {
        var exchange = new DirectExchange(EXCHANGE, true, false);
        var queue = new Queue(QUEUE, true);

        return new Declarables(
                exchange,
                queue,
                BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY));
    }
}
