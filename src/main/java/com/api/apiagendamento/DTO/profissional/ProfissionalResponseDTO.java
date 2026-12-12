package com.api.apiagendamento.DTO.profissional;

import com.api.apiagendamento.Entity.Profissional;

public record ProfissionalResponseDTO(
        Long id,
        String nome,
        String tipoProfissional
) {
    public ProfissionalResponseDTO(Profissional profissional){
        this(profissional.getId(), profissional.getNome(), profissional.getTipoProfissional());
    }
}
