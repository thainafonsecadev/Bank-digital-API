package com.thainafonsecadev.bancodigital.Controller;

import com.thainafonsecadev.bancodigital.DTO.ContaRequest;
import com.thainafonsecadev.bancodigital.DTO.ContaResponse;
import com.thainafonsecadev.bancodigital.Service.ContaService;
import com.thainafonsecadev.bancodigital.Model.Conta;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/contas")
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaResponse abrirConta(@RequestBody @Valid ContaRequest request) {
        Conta conta = contaService.abrirConta(request.getClienteId(), request.getTipoConta());
        return new ContaResponse(conta);
    }

    @GetMapping("/{idConta}")
    public ContaResponse consultarConta(@PathVariable UUID idConta) {
        Conta conta = contaService.consultarConta(idConta);
        return new ContaResponse(conta);
    }

    @PutMapping("/{idConta}/status")
    public ContaResponse atualizarStatus(@PathVariable UUID idConta,
                                         @RequestParam String status) {
        Conta contaAtualizada = contaService.atualizarStatus(idConta, status);
        return new ContaResponse(contaAtualizada);
    }

    @DeleteMapping("/{idConta}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerConta(@PathVariable UUID idConta) {
        contaService.removerConta(idConta);
    }

    @GetMapping
    public List<ContaResponse> listarContas() {
        return contaService.listarContas()
                .stream()
                .map(ContaResponse::new)
                .toList();
    }
}