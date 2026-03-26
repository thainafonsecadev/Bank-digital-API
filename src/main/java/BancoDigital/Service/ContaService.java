package BancoDigital.Service;

import BancoDigital.Model.*;
import BancoDigital.Repository.ClienteRepository;
import BancoDigital.Repository.ContaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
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

    public Conta abrirConta(UUID idCliente, String tipoConta) {


        Client cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Cliente não encontrado com ID: " + idCliente
                        )
                );

        TipoConta tipo;
        try {
            tipo = TipoConta.valueOf(tipoConta.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de conta inválido. Use PF ou PJ"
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
        conta.setSaldo(0.0);
        conta.setDataCriacao(Instant.now());

        return contaRepository.save(conta);
    }

    public Conta consultarConta(UUID idConta) {
        return contaRepository.findById(idConta)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Conta não encontrada"
                        )
                );
    }

    public Conta atualizarStatus(UUID idConta, String novoStatus) {

        Conta conta = contaRepository.findById(idConta)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Conta não encontrada"
                        )
                );

        StatusConta status;
        try {
            status = StatusConta.valueOf(novoStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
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
        conta.setDataAtualizacao(Instant.now());

        return contaRepository.save(conta);
    }

    public void removerConta(UUID idConta) {

        Conta conta = contaRepository.findById(idConta)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Conta não encontrada"
                        )
                );

        if (!conta.getStatus().equals(StatusConta.TEMPORARIO)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Apenas contas TEMPORARIO podem ser removidas"
            );
        }

        contaRepository.delete(conta);
    }

    public List<Conta> listarContas() {
        return contaRepository.findAll();
    }

    public void deletarConta(UUID idConta) {
        Conta conta = contaRepository.findById(idConta)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Conta não encontrada"
                        )
                );

        contaRepository.delete(conta);
    }
};