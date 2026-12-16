package com.thainafonsecadev.bancodigital.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteRequest {

    @NotBlank(message = "Nome completo é obrigatório")
    private String nomeCompleto;

    @NotBlank(message = "CPF/CNPJ é obrigatório")
    @Pattern(regexp = "[0-9.\\-/ ]+", message = "CPF/CNPJ inválido")
    private String cpfCnpj;

    @Email(message = "E-mail inválido")
    @NotBlank(message = "E-mail é obrigatório")
    private String email;

    @NotBlank(message = "Data de nascimento é obrigatória")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Data de nascimento deve estar no formato ISO (yyyy-MM-dd)")
    private String dataNascimento;

    @Valid
    @NotNull(message = "Endereço é obrigatório")
    private EnderecoRequest endereco;
}
