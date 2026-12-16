package com.thainafonsecadev.bancodigital.DTO;

import com.thainafonsecadev.bancodigital.Model.Conta;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
public class ContaResponse {

    private final String idConta;
    private final String tipoConta;
    private final String status;
    private final BigDecimal saldo;
    private final Instant dataCriacao;
    private final Instant dataAtualizacao;
    private final String clienteId;
    private final String nomeCliente;
    private final String cpfCnpj;

    public ContaResponse(Conta conta) {
        this.idConta = conta.getIdConta().toString();
        this.tipoConta = conta.getTipoConta().name();
        this.status = conta.getStatus().name();
        this.saldo = conta.getSaldo();
        this.dataCriacao = conta.getDataCriacao();
        this.dataAtualizacao = conta.getDataAtualizacao();
        this.clienteId = conta.getClienteId().toString();
        this.nomeCliente = conta.getCliente().getNomeCompleto();
        this.cpfCnpj = mascararDocumento(conta.getCliente().getCpfCnpj());
    }

    private String mascararDocumento(String documento) {
        if (documento == null || documento.length() < 4) {
            return null;
        }
        return "*".repeat(documento.length() - 2) + documento.substring(documento.length() - 2);
    }
}
