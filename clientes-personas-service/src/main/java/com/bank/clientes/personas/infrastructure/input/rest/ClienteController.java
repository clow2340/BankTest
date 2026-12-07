package com.bank.clientes.personas.infrastructure.input.rest;

import com.bank.clientes.personas.application.dto.ActualizarClienteDTO;
import com.bank.clientes.personas.application.dto.ClienteResponseDTO;
import com.bank.clientes.personas.application.dto.CrearClienteDTO;
import com.bank.clientes.personas.application.usecase.CrearClienteUseCase;
import com.bank.clientes.personas.application.usecase.EliminarClienteService;
import com.bank.clientes.personas.domain.model.Cliente;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.clientes.personas.application.usecase.ActualizarClienteService;
import com.bank.clientes.personas.application.usecase.ConsultarClienteService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

        private final CrearClienteUseCase crearClienteUseCase;
        private final ConsultarClienteService consultarClienteService;
        private final ActualizarClienteService actualizarClienteService;
        private final EliminarClienteService eliminarClienteService;

        public ClienteController(
                        CrearClienteUseCase crearClienteUseCase,
                        ConsultarClienteService consultarClienteService,
                        ActualizarClienteService actualizarClienteService,
                        EliminarClienteService eliminarClienteService) {
                this.crearClienteUseCase = crearClienteUseCase;
                this.consultarClienteService = consultarClienteService;
                this.actualizarClienteService = actualizarClienteService;
                this.eliminarClienteService = eliminarClienteService;
        }

        @PostMapping
        public ResponseEntity<ClienteResponseDTO> crear(
                        @Valid @RequestBody CrearClienteDTO solicitud) {
                Cliente cliente = crearClienteUseCase.ejecutar(solicitud);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(ClienteResponseDTO.desde(cliente));
        }

        @GetMapping("/{clienteId}")
        public ResponseEntity<ClienteResponseDTO> consultar(
                        @PathVariable("clienteId") @Positive Long clienteId) {
                return ResponseEntity.of(
                                consultarClienteService.buscarPorId(clienteId)
                                                .map(ClienteResponseDTO::desde));
        }

        @GetMapping
        public List<ClienteResponseDTO> listar() {
                return consultarClienteService.buscarTodos().stream()
                                .map(ClienteResponseDTO::desde)
                                .toList();
        }

        @PutMapping("/{clienteId}")
        public ResponseEntity<ClienteResponseDTO> actualizar(
                        @PathVariable("clienteId") @Positive Long clienteId,
                        @Valid @RequestBody ActualizarClienteDTO solicitud) {
                return ResponseEntity.of(
                                actualizarClienteService.ejecutar(clienteId, solicitud)
                                                .map(ClienteResponseDTO::desde));
        }

        @DeleteMapping("/{clienteId}")
        public ResponseEntity<Void> eliminar(@PathVariable("clienteId") @Positive Long clienteId) {
                if (!eliminarClienteService.ejecutar(clienteId)) {
                        return ResponseEntity.notFound().build();
                }

                return ResponseEntity.noContent().build();
        }

}
