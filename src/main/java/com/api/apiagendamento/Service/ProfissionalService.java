package com.api.apiagendamento.Service;


import com.api.apiagendamento.Entity.Cliente;
import com.api.apiagendamento.Entity.Profissional;
import com.api.apiagendamento.Repository.ClienteRepository;
import com.api.apiagendamento.Repository.ProfissionalRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfissionalService {
    private final ProfissionalRepository profissionalRepository;

    @Transactional
    public Profissional buscarPorId(Long id){

        return profissionalRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Profissional não encontrado!"));
    }
}
