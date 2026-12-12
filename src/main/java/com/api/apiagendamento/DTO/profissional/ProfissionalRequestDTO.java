package com.api.apiagendamento.DTO.profissional;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfissionalRequestDTO(
        @NotBlank(message = "O nome é obrigatório!")
        @Size(max = 120, message = "No máximo 120 caracteres!")
        String nome,

        @NotBlank(message = "Informe a sua profissão!")
        @Size(max = 120)
        String tipoProfissional
) {

}
