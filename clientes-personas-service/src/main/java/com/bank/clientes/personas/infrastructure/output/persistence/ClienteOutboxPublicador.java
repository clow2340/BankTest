package com.bank.clientes.personas.infrastructure.output.persistence;

import com.bank.clientes.personas.application.evento.ClienteEstadoEvento;
import com.bank.clientes.personas.infrastructure.config.ClienteRabbitConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class ClienteOutboxPublicador {

    private static final Logger log = LoggerFactory.getLogger(ClienteOutboxPublicador.class);

    private final ClienteOutboxJpaRepository repositorio;
    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public ClienteOutboxPublicador(
            ClienteOutboxJpaRepository repositorio,
            RabbitTemplate rabbitTemplate,
            JsonMapper jsonMapper) {
        this.repositorio = repositorio;
        this.rabbitTemplate = rabbitTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Scheduled(fixedDelayString = "${bank.outbox.intervalo-ms:2000}")
    public void publicarPendientes() {
        for (ClienteOutboxJpaEntity fila : repositorio.findTop20ByPublicadoFalseOrderByRevisionAsc()) {
            ClienteEstadoEvento evento = fila.aEvento();

            if (!publicar(evento)) {
                return;
            }

            repositorio.marcarPublicado(evento.revision());
            log.info("Publicacion confirmada por RabbitMQ y registrada en outbox eventoId={} revision={}",
                    evento.eventoId(), evento.revision());
        }
    }

    private boolean publicar(ClienteEstadoEvento evento) {
        var mensaje = MessageBuilder
                .withBody(jsonMapper.writeValueAsBytes(evento))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setMessageId(evento.eventoId().toString())
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build();

        var correlacion = new CorrelationData();

        try {
            rabbitTemplate.send(
                    ClienteRabbitConfiguration.EXCHANGE,
                    ClienteRabbitConfiguration.ROUTING_KEY,
                    mensaje,
                    correlacion);

            var confirmacion = correlacion.getFuture().get(5, TimeUnit.SECONDS);
            if (confirmacion.ack() && correlacion.getReturned() == null) {
                return true;
            }

            log.warn("RabbitMQ rechazó o devolvió el evento {}", evento.eventoId());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (AmqpException | ExecutionException | TimeoutException exception) {
            log.warn("No se confirmó la publicación del evento {}",
                    evento.eventoId(), exception);
        }

        return false;
    }
}
