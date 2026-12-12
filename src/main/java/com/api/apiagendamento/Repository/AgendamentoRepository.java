package com.api.apiagendamento.Repository;


import com.api.apiagendamento.Entity.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgendamentoRepository
        extends JpaRepository<Agendamento, Long> {

    // futuras consultas especificas
}
