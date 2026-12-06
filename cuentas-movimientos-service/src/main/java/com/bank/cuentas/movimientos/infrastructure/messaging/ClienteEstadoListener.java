package com.bank.cuentas.movimientos.infrastructure.messaging;

import com.bank.cuentas.movimientos.application.evento.ClienteEstadoEvento;
import com.bank.cuentas.movimientos.infrastructure.output.persistence.ClienteProyeccionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ClienteEstadoListener {

    private static final Logger log = LoggerFactory.getLogger(ClienteEstadoListener.class);

    private final JsonMapper jsonMapper;
    private final ClienteProyeccionRepository repositorio;

    public ClienteEstadoListener(
            JsonMapper jsonMapper,
            ClienteProyeccionRepository repositorio) {
        this.jsonMapper = jsonMapper;
        this.repositorio = repositorio;
    }

    @RabbitListener(queues = "bank.cuentas.cliente-estado")
    public void recibir(Message mensaje) {
        ClienteEstadoEvento evento;
        try {
            evento = jsonMapper.readValue(mensaje.getBody(), ClienteEstadoEvento.class);
        } catch (JacksonException exception) {
            throw new AmqpRejectAndDontRequeueException(
                    "El evento de cliente contiene JSON inválido", exception);
        }

        if (evento == null || evento.eventoId() == null
                || evento.clienteId() == null || evento.clienteId() <= 0
                || evento.revision() <= 0 || evento.activo() == null
                || evento.nombre() == null || evento.nombre().isBlank()
                || evento.nombre().length() > 255) {
            throw new AmqpRejectAndDontRequeueException(
                    "El evento de cliente contiene datos inválidos");
        }

        log.debug("Evento de cliente recibido eventoId={} revision={}", evento.eventoId(), evento.revision());
        repositorio.aplicar(evento);
        log.info("Evento de cliente procesado eventoId={} revision={}", evento.eventoId(), evento.revision());
    }
}
