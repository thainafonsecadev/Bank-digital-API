package com.thainafonsecadev.bancodigital.Service;

import com.thainafonsecadev.bancodigital.Model.Client;
import com.thainafonsecadev.bancodigital.Model.Conta;
import com.thainafonsecadev.bancodigital.Model.StatusConta;
import com.thainafonsecadev.bancodigital.Model.TipoConta;
import com.thainafonsecadev.bancodigital.Repository.ClienteRepository;
import com.thainafonsecadev.bancodigital.Repository.ContaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ContaServiceTest {

    private ContaRepository contaRepository;
    private ClienteRepository clienteRepository;
    private ContaService contaService;
    private Client cliente;

    @BeforeEach
    void setUp() {
        contaRepository = mock(ContaRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        contaService = new ContaService(contaRepository, clienteRepository);
        cliente = new Client();
        cliente.setCpfCnpj("12345678901");
    }

    @Test
    void abrirContaCriaContaTemporariaComSaldoZero() {
        UUID clienteId = UUID.randomUUID();
        when(clienteRepository.findByIdForUpdate(clienteId)).thenReturn(Optional.of(cliente));
        when(contaRepository.save(any(Conta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Conta conta = contaService.abrirConta(clienteId, "pf");

        assertEquals(TipoConta.PF, conta.getTipoConta());
        assertEquals(StatusConta.TEMPORARIO, conta.getStatus());
        assertEquals(BigDecimal.ZERO, conta.getSaldo());
        assertEquals(cliente, conta.getCliente());
        verify(contaRepository).save(conta);
    }

    @Test
    void abrirContaRejeitaClienteSemContaTemporaria() {
        UUID clienteId = UUID.randomUUID();
        when(clienteRepository.findByIdForUpdate(clienteId)).thenReturn(Optional.of(cliente));
        when(contaRepository.existsByCliente_IdAndStatus(clienteId, StatusConta.TEMPORARIO)).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> contaService.abrirConta(clienteId, "PF"));

        verify(contaRepository, never()).save(any());
    }

    @Test
    void abrirContaRejeitaTipoIncompativelComDocumento() {
        UUID clienteId = UUID.randomUUID();
        cliente.setCpfCnpj("12345678901234");
        when(clienteRepository.findByIdForUpdate(clienteId)).thenReturn(Optional.of(cliente));

        assertThrows(ResponseStatusException.class, () -> contaService.abrirConta(clienteId, "PF"));

        verify(contaRepository, never()).save(any());
    }

    @Test
    void consultarContaInexistenteRetornaNotFound() {
        UUID contaId = UUID.randomUUID();
        when(contaRepository.findById(contaId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> contaService.consultarConta(contaId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void atualizarStatusAprovaContaTemporaria() {
        UUID contaId = UUID.randomUUID();
        Conta conta = new Conta();
        conta.setStatus(StatusConta.TEMPORARIO);
        when(contaRepository.findByIdForUpdate(contaId)).thenReturn(Optional.of(conta));
        when(contaRepository.save(conta)).thenReturn(conta);

        Conta atualizada = contaService.atualizarStatus(contaId, "aprovada");

        assertEquals(StatusConta.APROVADA, atualizada.getStatus());
    }

    @Test
    void atualizarStatusNaoPermiteRetornarParaTemporario() {
        UUID contaId = UUID.randomUUID();
        Conta conta = new Conta();
        conta.setStatus(StatusConta.TEMPORARIO);
        when(contaRepository.findByIdForUpdate(contaId)).thenReturn(Optional.of(conta));

        assertThrows(ResponseStatusException.class,
                () -> contaService.atualizarStatus(contaId, "TEMPORARIO"));

        verify(contaRepository, never()).save(any());
    }

    @Test
    void removerContaExcluiContaTemporaria() {
        UUID contaId = UUID.randomUUID();
        Conta conta = new Conta();
        conta.setStatus(StatusConta.TEMPORARIO);
        when(contaRepository.findByIdForUpdate(contaId)).thenReturn(Optional.of(conta));

        contaService.removerConta(contaId);

        verify(contaRepository).delete(conta);
    }

    @Test
    void removerContaRejeitaContaAprovada() {
        UUID contaId = UUID.randomUUID();
        Conta conta = new Conta();
        conta.setStatus(StatusConta.APROVADA);
        when(contaRepository.findByIdForUpdate(contaId)).thenReturn(Optional.of(conta));

        assertThrows(ResponseStatusException.class, () -> contaService.removerConta(contaId));

        verify(contaRepository, never()).delete(any());
    }
}
