package com.thainafonsecadev.bancodigital.Controller;

import com.thainafonsecadev.bancodigital.DTO.ClienteRequest;
import com.thainafonsecadev.bancodigital.DTO.ClienteResponse;
import com.thainafonsecadev.bancodigital.Model.Client;
import com.thainafonsecadev.bancodigital.Model.Endereco;
import com.thainafonsecadev.bancodigital.Repository.ClienteRepository;
import com.thainafonsecadev.bancodigital.Service.ViaCepService;
import com.thainafonsecadev.bancodigital.Validation.DocumentoValidator;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final ViaCepService viaCepService;

    public ClienteController(ClienteRepository clienteRepository, ViaCepService viaCepService) {
        this.clienteRepository = clienteRepository;
        this.viaCepService = viaCepService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse criarCliente(@RequestBody @Valid ClienteRequest clienteRequest) {
        String cpfCnpj = clienteRequest.getCpfCnpj().replaceAll("\\D", "");
        if (!DocumentoValidator.isValid(cpfCnpj)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF/CNPJ inválido");
        }

        try {
            if (!LocalDate.parse(clienteRequest.getDataNascimento()).isBefore(LocalDate.now())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data de nascimento deve estar no passado");
            }
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data de nascimento inválida");
        }

        clienteRepository.findByCpfCnpj(cpfCnpj).ifPresent(c -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe um cliente cadastrado com esse CPF/CNPJ");
        });

        Endereco endereco = viaCepService.buscarEnderecoPorCep(
                clienteRequest.getEndereco().getCep());

        Client cliente = new Client();
        cliente.setNomeCompleto(clienteRequest.getNomeCompleto());
        cliente.setCpfCnpj(cpfCnpj);
        cliente.setEmail(clienteRequest.getEmail());
        cliente.setDataNascimento(clienteRequest.getDataNascimento());
        cliente.setEndereco(endereco);

        return new ClienteResponse(clienteRepository.save(cliente));
    }
}
