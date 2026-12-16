package com.api.apiagendamento.Service;

import com.api.apiagendamento.DTO.profissional.ProfissionalRequestDTO;
import com.api.apiagendamento.DTO.profissional.ProfissionalResponseDTO;
import com.api.apiagendamento.Entity.Profissional;
import com.api.apiagendamento.Repository.AgendamentoRepository;
import com.api.apiagendamento.Repository.ProfissionalRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfissionalService {
    private final ProfissionalRepository profissionalRepository;
    private final AgendamentoRepository agendamentoRepository;

    @Transactional
    public ProfissionalResponseDTO buscarPorId(Long id){

        Profissional profissional = buscarEntidadePorId(id);

        return new ProfissionalResponseDTO(profissional);
    }


    /*
    Cadastro de profissional
    futuramente criar verificação para dois profissionais iguais
     */
    @Transactional
    public ProfissionalResponseDTO cadastrarProfissional(ProfissionalRequestDTO dto){
        Profissional profissional = new Profissional(
                dto.nome(),
                dto.tipoProfissional()
        );

        Profissional salvo = profissionalRepository.save(profissional);

        return new ProfissionalResponseDTO(salvo);
    }

    // Lista de profissionais
    @Transactional
    public List<ProfissionalResponseDTO> listarProfissionais(){
        return profissionalRepository.findAll()
                .stream()
                .map(ProfissionalResponseDTO::new)
                .toList();
    }

    // Atualiza Profissional
    @Transactional
    public ProfissionalResponseDTO atualizarProfissional(Long id, ProfissionalRequestDTO dto){
        Profissional profissional = buscarEntidadePorId(id);

        profissional.atualizarDados(dto.nome(), dto.tipoProfissional());

        return new ProfissionalResponseDTO(profissional);
    }

    // Excluir Profissional
    @Transactional
    public void excluirProfissional(Long id){
        Profissional profissional = buscarEntidadePorId(id);

        if (agendamentoRepository.existsByProfissional_Id(id)) {
            throw new IllegalStateException("Não é possível excluir um profissional com agendamento registrado!");
        }

        profissionalRepository.delete(profissional);
    }

    // Método auxiliar
    private Profissional buscarEntidadePorId(Long id) {

        return profissionalRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Profissional não encontrado!")
                );
    }
}
