package com.api.apiagendamento.DTO.agendamento;

import com.api.apiagendamento.Entity.Agendamento;
import com.api.apiagendamento.Entity.StatusAgendamento;

import java.time.LocalDateTime;

public record AgendamentoResponseDTO(
        Long id,
        Long idCliente,
        String nomeCliente,
        Long idProfissional,
        String nomeProfissional,
        LocalDateTime inicio,
        LocalDateTime fim,
        StatusAgendamento statusAgendamento
) {
    public AgendamentoResponseDTO(Agendamento agendamento){
        this(
                agendamento.getId(),
                agendamento.getCliente().getId(),
                agendamento.getCliente().getNome(),
                agendamento.getProfissional().getId(),
                agendamento.getProfissional().getNome(),
                agendamento.getInicio(),
                agendamento.getFim(),
                agendamento.getStatusAgendamento()
        );
    }
}
