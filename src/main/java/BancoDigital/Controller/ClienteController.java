package BancoDigital.Controller;

import BancoDigital.DTO.ClienteRequest;
import BancoDigital.Model.Client;
import BancoDigital.Repository.ClienteRepository;
import BancoDigital.Service.ViaCepService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/clientes")
    public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final ViaCepService viaCepService;

    public ClienteController(ClienteRepository clienteRepository, ViaCepService viaCepService) {
        this.clienteRepository = clienteRepository;
        this.viaCepService = viaCepService;
    }

    @RestController
    @RequestMapping("/clientes")
    public class ClientesController {

        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public Client criarCliente(
                @RequestBody @Valid ClienteRequest clienteRequest) {

            Client cliente = new Client();
            cliente.setNomeCompleto(clienteRequest.getNomeCompleto());
            cliente.setCpfCnpj(clienteRequest.getCpfCnpj());
            cliente.setEndereco(clienteRequest.getEndereco().getCep());

            cliente.setId(UUID.randomUUID());

            return clienteRepository.save(cliente);
        }
    }
}

