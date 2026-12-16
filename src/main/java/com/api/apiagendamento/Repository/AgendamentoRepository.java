package com.api.apiagendamento.Repository;


import com.api.apiagendamento.Entity.Agendamento;
import com.api.apiagendamento.Entity.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AgendamentoRepository
        extends JpaRepository<Agendamento, Long> {

    long countByCliente_IdAndStatusAgendamento(
            Long idCliente,
            StatusAgendamento status
    );

    boolean existsByProfissional_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
            Long idProfissional,
            StatusAgendamento statusAgendamento,
            LocalDateTime novoFim,
            LocalDateTime novoInicio
    );

    boolean existsByCliente_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
            Long idCliente,
            StatusAgendamento status,
            LocalDateTime novoFim,
            LocalDateTime novoInicio
    );

    boolean existsByCliente_Id(
            Long clienteId
    );

    boolean existsByProfissional_Id(
            Long profissionalId
    );
}
