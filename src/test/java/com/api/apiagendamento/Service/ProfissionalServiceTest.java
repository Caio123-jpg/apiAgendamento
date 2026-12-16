package com.api.apiagendamento.Service;

import com.api.apiagendamento.DTO.cliente.ClienteRequestDTO;
import com.api.apiagendamento.DTO.cliente.ClienteResponseDTO;
import com.api.apiagendamento.DTO.profissional.ProfissionalRequestDTO;
import com.api.apiagendamento.DTO.profissional.ProfissionalResponseDTO;
import com.api.apiagendamento.Entity.Cliente;
import com.api.apiagendamento.Entity.Profissional;
import com.api.apiagendamento.Repository.AgendamentoRepository;
import com.api.apiagendamento.Repository.ClienteRepository;
import com.api.apiagendamento.Repository.ProfissionalRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
public class ProfissionalServiceTest {

    @Mock
    private ProfissionalRepository profissionalRepository;

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @InjectMocks
    private ProfissionalService profissionalService;

    // Teste de cadastro
    @Test
    void deveCadastrarProfissionalComSucesso() {

        ProfissionalRequestDTO dto = new ProfissionalRequestDTO(
                "João Silva",
                "Mecânico"
        );

        when(profissionalRepository.save(any(Profissional.class))).thenAnswer(invocation -> {
            Profissional profissional = invocation.getArgument(0);
            return profissional;
        });

        ProfissionalResponseDTO resposta = profissionalService.cadastrarProfissional(dto);

        assertNotNull(resposta);
        assertEquals(new ProfissionalResponseDTO(null, "João Silva", "Mecânico"), resposta);

        verify(profissionalRepository).save(any(Profissional.class));
    }


    //Listar profissional
    @Test
    void deveListarProfissionais() {

        List<Profissional> profissional = List.of(
                new Profissional("João Silva", "mecânico"),
                new Profissional("Maria Souza", "confeiteira")
        );

        when(profissionalRepository.findAll()).thenReturn(profissional);

        List<ProfissionalResponseDTO> resposta = profissionalService.listarProfissionais();

        assertEquals(2, resposta.size());
        assertEquals("João Silva", resposta.get(0).nome());
        assertEquals("Maria Souza", resposta.get(1).nome());

        verify(profissionalRepository).findAll();
    }


    // Buscar profissional por id
    @Test
    void deveBuscarProfissionalPorId() {

        Long id = 1L;

        Profissional profissional = new Profissional("João Silva", "mecânico");

        when(profissionalRepository.findById(id)).thenReturn(Optional.of(profissional));

        ProfissionalResponseDTO resposta = profissionalService.buscarPorId(id);

        assertNotNull(resposta);
        assertEquals("João Silva", resposta.nome());

        verify(profissionalRepository).findById(id);
    }


    // Impedir busca de profissional inexistente
    @Test
    void naoDeveBuscarProfissionalInexistente() {

        Long id = 1L;

        when(profissionalRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
                profissionalService.buscarPorId(id)
        );

        verify(profissionalRepository).findById(id);
    }


    // Atualizar profissional com sucesso
    @Test
    void deveAtualizarClienteComSucesso() {

        Long id = 1L;

        Profissional profissional = new Profissional("João Silva", "Mecânico");

        ProfissionalRequestDTO dto = new ProfissionalRequestDTO(
                "João Santos",
                "Mecânico"
        );

        when(profissionalRepository.findById(id)).thenReturn(Optional.of(profissional));

        ProfissionalResponseDTO resposta = profissionalService.atualizarProfissional(id, dto);

        assertEquals("João Santos", resposta.nome());

        verify(profissionalRepository).findById(id);
    }


    // Excluir profissional sem agendamento com sucesso
    @Test
    void deveExcluirProfisisonalSemAgendamentos() {

        Long id = 1L;

        Profissional profissional = new Profissional("João Silva", "Mecânico");

        when(profissionalRepository.findById(id)).thenReturn(Optional.of(profissional));
        when(agendamentoRepository.existsByProfissional_Id(id)).thenReturn(false);

        assertDoesNotThrow(() -> profissionalService.excluirProfissional(id));

        verify(profissionalRepository).delete(profissional);
    }


    // Impedir exclusão de profissional com agendamento
    @Test
    void naoDeveExcluirProfissionalComAgendamentos() {

        Long id = 1L;

        Profissional profissional = new Profissional("João Silva", "Mecânico");

        when(profissionalRepository.findById(id)).thenReturn(Optional.of(profissional));
        when(agendamentoRepository.existsByProfissional_Id(id)).thenReturn(true);

        assertThrows(IllegalStateException.class, () ->
                profissionalService.excluirProfissional(id)
        );

        verify(profissionalRepository, never()).delete(any(Profissional.class));
    }
}
