package com.bank.cuentas.movimientos.infrastructure.input.rest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class RegistroSolicitudesFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RegistroSolicitudesFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest solicitud, HttpServletResponse respuesta,
            FilterChain cadena) throws ServletException, IOException {
        long inicio = System.nanoTime();
        int estado = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        try {
            cadena.doFilter(solicitud, respuesta);
            estado = respuesta.getStatus();
        } finally {
            Object ruta = solicitud.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
            if (ruta != null) {
                long duracionMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicio);
                log.info("{} {} respondio {} en {} ms",
                        solicitud.getMethod(), ruta, estado, duracionMs);
            }
        }
    }
}
