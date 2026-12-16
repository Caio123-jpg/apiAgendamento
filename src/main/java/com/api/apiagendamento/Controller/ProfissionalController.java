package com.api.apiagendamento.Controller;

import com.api.apiagendamento.DTO.profissional.ProfissionalRequestDTO;
import com.api.apiagendamento.DTO.profissional.ProfissionalResponseDTO;
import com.api.apiagendamento.Service.ProfissionalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/profissionais")
@RequiredArgsConstructor
public class ProfissionalController {

    private final ProfissionalService profissionalService;

    // Criar profissionais
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfissionalResponseDTO cadastrarProfissional(@RequestBody @Valid ProfissionalRequestDTO dto){
        return profissionalService.cadastrarProfissional(dto);
    }

    // Listar profissionais
    @GetMapping
    public List<ProfissionalResponseDTO> listarProfissionais(){
        return profissionalService.listarProfissionais();
    }

    //Buscar por id
    @GetMapping("/{id}")
    public ProfissionalResponseDTO buscarPorId(@PathVariable Long id){
        return profissionalService.buscarPorId(id);
    }

    // Atualizar Profissionais
    @PutMapping("/{id}")
    public ProfissionalResponseDTO atualizarProfissionais(@PathVariable Long id, @RequestBody @Valid ProfissionalRequestDTO dto){
        return profissionalService.atualizarProfissional(id, dto);
    }

    // Excluir Profissionais
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirProfissional(@PathVariable Long id){
        profissionalService.excluirProfissional(id);
    }
}
