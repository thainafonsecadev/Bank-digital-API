package com.thainafonsecadev.bancodigital.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class ContaRequest {
    @NotNull(message = "ID do cliente é obrigatório")
    private UUID clienteId;

    @NotBlank(message = "Tipo da conta é obrigatório")
    @Pattern(regexp = "(?i)PF|PJ", message = "Tipo de conta inválido. Use PF ou PJ")
    private String tipoConta;
}
