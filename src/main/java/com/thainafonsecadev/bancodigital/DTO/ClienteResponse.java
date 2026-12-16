package com.thainafonsecadev.bancodigital.DTO;

import com.thainafonsecadev.bancodigital.Model.Client;
import com.thainafonsecadev.bancodigital.Model.Endereco;
import lombok.Getter;

import java.util.UUID;

@Getter
public class ClienteResponse {

    private final UUID id;
    private final String nomeCompleto;
    private final String cpfCnpj;
    private final String email;
    private final String dataNascimento;
    private final Endereco endereco;

    public ClienteResponse(Client cliente) {
        this.id = cliente.getId();
        this.nomeCompleto = cliente.getNomeCompleto();
        this.cpfCnpj = mascararDocumento(cliente.getCpfCnpj());
        this.email = cliente.getEmail();
        this.dataNascimento = cliente.getDataNascimento();
        this.endereco = cliente.getEndereco();
    }

    private String mascararDocumento(String documento) {
        if (documento == null || documento.length() < 4) {
            return null;
        }
        return "*".repeat(documento.length() - 2) + documento.substring(documento.length() - 2);
    }
}
