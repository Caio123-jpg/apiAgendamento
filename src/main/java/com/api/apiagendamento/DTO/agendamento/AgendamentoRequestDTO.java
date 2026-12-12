package com.api.apiagendamento.DTO.agendamento;

import com.api.apiagendamento.Entity.StatusAgendamento;
import jakarta.validation.constraints.NotNull;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

public record AgendamentoRequestDTO(

        @NotNull(message = "Informe o inicio!")
        LocalDateTime inicio,

        @NotNull(message = "Informe o fim!")
        LocalDateTime fim,

        @NotNull(message = "Informe o cliente!")
        Long idCliente,

        @NotNull(message = "Informe o profissional!")
        Long idProfissonal
) {
}
