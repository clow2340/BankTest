package com.bank.clientes.personas.application.usecase;

import com.bank.clientes.personas.application.dto.CrearClienteDTO;
import com.bank.clientes.personas.application.port.out.ClienteEventoOutbox;
import com.bank.clientes.personas.application.port.out.PasswordHasher;
import com.bank.clientes.personas.domain.exception.ClienteYaExisteException;
import com.bank.clientes.personas.domain.model.Cliente;
import com.bank.clientes.personas.domain.port.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrearClienteServiceTest {

        @Mock
        private ClienteRepository clienteRepository;

        @Mock
        private PasswordHasher passwordHasher;

        @Mock
        private ClienteEventoOutbox clienteEventoOutbox;

        @InjectMocks
        private CrearClienteService crearClienteService;

        @Test
        void debeGuardarClienteConContrasenaHasheada() {
                CrearClienteDTO dto = new CrearClienteDTO(
                                "Juan Pérez",
                                "Masculino",
                                30,
                                "123456789",
                                "Calle 10",
                                "3001234567",
                                "clave-original");

                when(clienteRepository.buscarPorIdentificacion("123456789"))
                                .thenReturn(Optional.empty());
                when(passwordHasher.hash("clave-original"))
                                .thenReturn("hash-seguro");
                when(clienteRepository.guardar(any(Cliente.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Cliente clienteGuardado = crearClienteService.ejecutar(dto);

                verify(clienteEventoOutbox).registrar(clienteGuardado);

                ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
                verify(clienteRepository).guardar(captor.capture());

                assertEquals("hash-seguro", captor.getValue().getContrasenaHash());
                assertEquals("Juan Pérez", clienteGuardado.getNombre());
        }

        @Test
        void debeRechazarUnaIdentificacionDuplicada() {
                CrearClienteDTO dto = new CrearClienteDTO(
                                "Juan Pérez",
                                "Masculino",
                                30,
                                "123456789",
                                "Calle 10",
                                "3001234567",
                                "clave-original");

                Cliente existente = new Cliente(
                                1L,
                                "Otra persona",
                                "Femenino",
                                28,
                                "123456789",
                                "Carrera 1",
                                "3000000000",
                                "hash-existente",
                                true);

                when(clienteRepository.buscarPorIdentificacion("123456789"))
                                .thenReturn(Optional.of(existente));

                assertThrows(
                                ClienteYaExisteException.class,
                                () -> crearClienteService.ejecutar(dto));

                verify(passwordHasher, never()).hash(any());
                verify(clienteRepository, never()).guardar(any(Cliente.class));
        }
}
