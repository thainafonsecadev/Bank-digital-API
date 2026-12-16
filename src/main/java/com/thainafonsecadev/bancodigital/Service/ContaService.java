package com.thainafonsecadev.bancodigital.Service;

import com.thainafonsecadev.bancodigital.Model.Client;
import com.thainafonsecadev.bancodigital.Model.Conta;
import com.thainafonsecadev.bancodigital.Model.StatusConta;
import com.thainafonsecadev.bancodigital.Model.TipoConta;
import com.thainafonsecadev.bancodigital.Repository.ClienteRepository;
import com.thainafonsecadev.bancodigital.Repository.ContaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final ClienteRepository clienteRepository;

    public ContaService(ContaRepository contaRepository,
                        ClienteRepository clienteRepository) {
        this.contaRepository = contaRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public Conta abrirConta(UUID idCliente, String tipoConta) {
        Client cliente = clienteRepository.findByIdForUpdate(idCliente)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente não encontrado com ID: " + idCliente
                ));

        TipoConta tipo;
        try {
            tipo = TipoConta.valueOf(tipoConta.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de conta inválido. Use PF ou PJ"
            );
        }

        if (cliente.getCpfCnpj() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cliente não possui CPF/CNPJ válido"
            );
        }
        int documentoLength = cliente.getCpfCnpj().replaceAll("\\D", "").length();
        if ((tipo == TipoConta.PF && documentoLength != 11)
                || (tipo == TipoConta.PJ && documentoLength != 14)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O tipo da conta não corresponde ao CPF/CNPJ do cliente"
            );
        }

        boolean existeContaTemp =
                contaRepository.existsByCliente_IdAndStatus(idCliente, StatusConta.TEMPORARIO);

        if (existeContaTemp) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cliente já possui conta temporária"
            );
        }

        Conta conta = new Conta();
        conta.setCliente(cliente);
        conta.setTipoConta(tipo);
        conta.setStatus(StatusConta.TEMPORARIO);
        conta.setSaldo(BigDecimal.ZERO);

        return contaRepository.save(conta);
    }

    @Transactional(readOnly = true)
    public Conta consultarConta(UUID idConta) {
        return contaRepository.findById(idConta)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conta não encontrada"
                ));
    }

    @Transactional
    public Conta atualizarStatus(UUID idConta, String novoStatus) {
        Conta conta = contaRepository.findByIdForUpdate(idConta)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conta não encontrada"
                ));

        StatusConta status;
        try {
            status = StatusConta.valueOf(novoStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status inválido. Use APROVADA ou REPROVADA"
            );
        }

        if (status == StatusConta.TEMPORARIO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status inválido. Use APROVADA ou REPROVADA"
            );
        }

        if (!conta.getStatus().equals(StatusConta.TEMPORARIO)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Apenas contas TEMPORARIO podem ser atualizadas"
            );
        }
        conta.setStatus(status);
        return contaRepository.save(conta);
    }

    @Transactional
    public void removerConta(UUID idConta) {
        Conta conta = contaRepository.findByIdForUpdate(idConta)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conta não encontrada"
                ));

        if (!conta.getStatus().equals(StatusConta.TEMPORARIO)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Apenas contas TEMPORARIO podem ser removidas"
            );
        }

        contaRepository.delete(conta);
    }

    @Transactional(readOnly = true)
    public List<Conta> listarContas() {
        return contaRepository.findAll();
    }
}