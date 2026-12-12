package com.api.apiagendamento.DTO.cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public record ClienteRequestDTO(
        @NotBlank(message = "O nome é obrigatório!")
        @Size(max =  120, message = "No máximo 120 caracteres!")
        String nome,

        @NotBlank(message = "O cpf é obrigatório!")
        @CPF(message = "Coloque um cpf válido!")
        String cpf
) {}