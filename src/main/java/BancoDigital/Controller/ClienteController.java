package BancoDigital.Controller;

import BancoDigital.DTO.ClienteRequest;
import BancoDigital.Model.Client;
import BancoDigital.Model.Endereco;
import BancoDigital.Repository.ClienteRepository;
import BancoDigital.Service.ViaCepService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
    public Client criarCliente(@RequestBody @Valid ClienteRequest clienteRequest) {
        clienteRepository.findByCpfCnpj(clienteRequest.getCpfCnpj()).ifPresent(c -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe um cliente cadastrado com esse CPF/CNPJ");
        });

        Endereco endereco = viaCepService.buscarEnderecoPorCep(
                clienteRequest.getEndereco().getCep());

        Client cliente = new Client();
        cliente.setNomeCompleto(clienteRequest.getNomeCompleto());
        cliente.setCpfCnpj(clienteRequest.getCpfCnpj());
        cliente.setEmail(clienteRequest.getEmail());
        cliente.setDataNascimento(clienteRequest.getDataNascimento());
        cliente.setEndereco(endereco);

        return clienteRepository.save(cliente);
    }
}
