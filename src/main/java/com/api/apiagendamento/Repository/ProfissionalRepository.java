package com.api.apiagendamento.Repository;


import com.api.apiagendamento.Entity.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfissionalRepository
        extends JpaRepository<Profissional, Long> {
}
