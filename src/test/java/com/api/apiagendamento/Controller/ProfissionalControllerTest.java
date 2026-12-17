package com.api.apiagendamento.Controller;

import com.api.apiagendamento.DTO.profissional.ProfissionalRequestDTO;
import com.api.apiagendamento.DTO.profissional.ProfissionalResponseDTO;
import com.api.apiagendamento.Exception.GlobalExceptionHandler;
import com.api.apiagendamento.Service.ProfissionalService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProfissionalControllerTest {

    @Mock
    private ProfissionalService profissionalService;

    @InjectMocks
    private ProfissionalController profissionalController;

    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void configurarMockMvc() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(profissionalController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void fecharValidator() {
        validator.close();
    }

    @Test
    void deveCadastrarProfissional() throws Exception {
        ProfissionalRequestDTO request = new ProfissionalRequestDTO(
                "Carlos Silva", "Mecânico"
        );
        when(profissionalService.cadastrarProfissional(request))
                .thenReturn(new ProfissionalResponseDTO(1L, "Carlos Silva", "Mecânico"));

        mockMvc.perform(post("/profissionais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Carlos Silva",
                                  "tipoProfissional": "Mecânico"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Carlos Silva"))
                .andExpect(jsonPath("$.tipoProfissional").value("Mecânico"));

        verify(profissionalService).cadastrarProfissional(request);
    }

    @Test
    void naoDeveCadastrarProfissionalComCamposInvalidos() throws Exception {
        mockMvc.perform(post("/profissionais")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "",
                                  "tipoProfissional": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isArray());

        verify(profissionalService, never()).cadastrarProfissional(any());
    }

    @Test
    void deveListarProfissionais() throws Exception {
        when(profissionalService.listarProfissionais()).thenReturn(List.of(
                new ProfissionalResponseDTO(1L, "Carlos Silva", "Mecânico"),
                new ProfissionalResponseDTO(2L, "Maria Souza", "Confeiteira")
        ));

        mockMvc.perform(get("/profissionais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].tipoProfissional").value("Mecânico"));

        verify(profissionalService).listarProfissionais();
    }

    @Test
    void deveBuscarProfissionalPorId() throws Exception {
        when(profissionalService.buscarPorId(1L))
                .thenReturn(new ProfissionalResponseDTO(1L, "Carlos Silva", "Mecânico"));

        mockMvc.perform(get("/profissionais/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Carlos Silva"));

        verify(profissionalService).buscarPorId(1L);
    }

    @Test
    void deveAtualizarProfissional() throws Exception {
        ProfissionalRequestDTO request = new ProfissionalRequestDTO(
                "Carlos Santos", "Eletricista"
        );
        when(profissionalService.atualizarProfissional(1L, request))
                .thenReturn(new ProfissionalResponseDTO(1L, "Carlos Santos", "Eletricista"));

        mockMvc.perform(put("/profissionais/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Carlos Santos",
                                  "tipoProfissional": "Eletricista"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carlos Santos"))
                .andExpect(jsonPath("$.tipoProfissional").value("Eletricista"));

        verify(profissionalService).atualizarProfissional(1L, request);
    }

    @Test
    void deveExcluirProfissionalERetornarNoContent() throws Exception {
        mockMvc.perform(delete("/profissionais/1"))
                .andExpect(status().isNoContent());

        verify(profissionalService).excluirProfissional(1L);
    }
}
