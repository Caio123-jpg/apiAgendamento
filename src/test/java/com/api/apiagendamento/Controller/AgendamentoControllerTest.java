package com.api.apiagendamento.Controller;

import com.api.apiagendamento.DTO.agendamento.AgendamentoRequestDTO;
import com.api.apiagendamento.DTO.agendamento.AgendamentoResponseDTO;
import com.api.apiagendamento.Entity.StatusAgendamento;
import com.api.apiagendamento.Exception.GlobalExceptionHandler;
import com.api.apiagendamento.Service.AgendamentoService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AgendamentoControllerTest {

    @Mock
    private AgendamentoService agendamentoService;

    @InjectMocks
    private AgendamentoController agendamentoController;

    private MockMvc mockMvc;

    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void configurarMockMvc() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(agendamentoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void fecharValidator() {
        validator.close();
    }

    @Test
    void deveCriarAgendamentoERetornarCreated() throws Exception {
        LocalDateTime inicio = LocalDateTime.of(2027, 1, 10, 10, 0);
        LocalDateTime fim = inicio.plusMinutes(30);
        AgendamentoRequestDTO request = new AgendamentoRequestDTO(
                inicio, fim, 1L, 2L
        );
        AgendamentoResponseDTO response = new AgendamentoResponseDTO(
                3L, 1L, "Cliente", 2L, "Profissional",
                inicio, fim, StatusAgendamento.AGENDADO
        );
        when(agendamentoService.criarAgendamento(request)).thenReturn(response);

        mockMvc.perform(post("/agendamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "inicio": "2027-01-10T10:00:00",
                                  "fim": "2027-01-10T10:30:00",
                                  "idCliente": 1,
                                  "idProfissional": 2
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.idCliente").value(1))
                .andExpect(jsonPath("$.nomeCliente").value("Cliente"))
                .andExpect(jsonPath("$.idProfissional").value(2))
                .andExpect(jsonPath("$.statusAgendamento").value("AGENDADO"));

        verify(agendamentoService).criarAgendamento(request);
    }

    @Test
    void naoDeveCriarAgendamentoComRequestInvalido() throws Exception {
        mockMvc.perform(post("/agendamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "inicio": null,
                                  "fim": null,
                                  "idCliente": 0,
                                  "idProfissional": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Bad Request"))
                .andExpect(jsonPath("$.caminho").value("/agendamentos"))
                .andExpect(jsonPath("$.mensagem").isArray());

        verify(agendamentoService, never()).criarAgendamento(any());
    }

    @Test
    void deveListarAgendamentos() throws Exception {
        LocalDateTime inicio = LocalDateTime.of(2027, 1, 10, 10, 0);
        AgendamentoResponseDTO response = new AgendamentoResponseDTO(
                3L, 1L, "Cliente", 2L, "Profissional",
                inicio, inicio.plusMinutes(30), StatusAgendamento.AGENDADO
        );
        when(agendamentoService.listarAgendamentos()).thenReturn(List.of(response));

        mockMvc.perform(get("/agendamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].nomeCliente").value("Cliente"))
                .andExpect(jsonPath("$[0].nomeProfissional").value("Profissional"));

        verify(agendamentoService).listarAgendamentos();
    }

    @Test
    void deveCancelarAgendamentoERetornarNoContent() throws Exception {
        mockMvc.perform(delete("/agendamentos/3"))
                .andExpect(status().isNoContent());

        verify(agendamentoService).cancelarAgendamento(3L);
    }

    @Test
    void deveConverterAgendamentoInexistenteEmNotFound() throws Exception {
        when(agendamentoService.cancelarAgendamento(99L))
                .thenThrow(new EntityNotFoundException("Agendamento não encontrado."));

        mockMvc.perform(delete("/agendamentos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Agendamento não encontrado."))
                .andExpect(jsonPath("$.caminho").value("/agendamentos/99"));
    }

    @Test
    void deveConverterFalhaDeCancelamentoEmConflict() throws Exception {
        when(agendamentoService.cancelarAgendamento(3L))
                .thenThrow(new IllegalStateException("Cancelamento não permitido."));

        mockMvc.perform(delete("/agendamentos/3"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem").value("Cancelamento não permitido."));
    }
}
