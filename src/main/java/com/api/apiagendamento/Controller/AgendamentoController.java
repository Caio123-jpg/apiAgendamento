package com.api.apiagendamento.Controller;

import com.api.apiagendamento.DTO.agendamento.AgendamentoRequestDTO;
import com.api.apiagendamento.DTO.agendamento.AgendamentoResponseDTO;
import com.api.apiagendamento.Service.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponseDTO criarAgendamento(@RequestBody @Valid AgendamentoRequestDTO dto){
        return agendamentoService.criarAgendamento(dto);
    }

    @GetMapping
    public List<AgendamentoResponseDTO> listarAgendamentos(){
        return agendamentoService.listarAgendamentos();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public AgendamentoResponseDTO desativarAgendamento(@PathVariable Long id){
        return agendamentoService.cancelarAgendamento(id);
    }
}
