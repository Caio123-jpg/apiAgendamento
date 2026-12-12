package com.api.apiagendamento.DTO.cliente;

import com.api.apiagendamento.Entity.Cliente;

public record ClienteResponseDTO(
        Long id,
        String nome
) {
    public ClienteResponseDTO(Cliente cliente){
        this(cliente.getId(), cliente.getNome());
    }
}
