package com.api.apiagendamento.DTO.agendamento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record AgendamentoRequestDTO(

        @NotNull(message = "Informe o inicio!")
        LocalDateTime inicio,

        @NotNull(message = "Informe o fim!")
        LocalDateTime fim,

        @NotNull(message = "Informe o cliente!")
        @Positive(message = "O ID do cliente deve ser positivo.")
        Long idCliente,

        @NotNull(message = "Informe o profissional!")
        @Positive(message = "O ID do profissional deve ser positivo.")
        Long idProfissional
) {
}
