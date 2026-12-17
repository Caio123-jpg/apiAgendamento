package com.api.apiagendamento.Controller;

import com.api.apiagendamento.DTO.cliente.ClienteRequestDTO;
import com.api.apiagendamento.DTO.cliente.ClienteResponseDTO;
import com.api.apiagendamento.Exception.GlobalExceptionHandler;
import com.api.apiagendamento.Service.ClienteService;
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
class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteController clienteController;

    private MockMvc mockMvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void configurarMockMvc() {
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(clienteController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void fecharValidator() {
        validator.close();
    }

    @Test
    void deveCadastrarClienteSemExporCpf() throws Exception {
        ClienteRequestDTO request = new ClienteRequestDTO(
                "João Silva", "529.982.247-25"
        );
        when(clienteService.cadastrarCliente(request))
                .thenReturn(new ClienteResponseDTO(1L, "João Silva"));

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "João Silva",
                                  "cpf": "529.982.247-25"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.cpf").doesNotExist());

        verify(clienteService).cadastrarCliente(request);
    }

    @Test
    void naoDeveCadastrarClienteComCpfInvalido() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "João Silva",
                                  "cpf": "123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").isArray());

        verify(clienteService, never()).cadastrarCliente(any());
    }

    @Test
    void deveListarClientesSemExporCpf() throws Exception {
        when(clienteService.listarClientes()).thenReturn(List.of(
                new ClienteResponseDTO(1L, "João Silva"),
                new ClienteResponseDTO(2L, "Maria Souza")
        ));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("João Silva"))
                .andExpect(jsonPath("$[0].cpf").doesNotExist());

        verify(clienteService).listarClientes();
    }

    @Test
    void deveBuscarClientePorId() throws Exception {
        when(clienteService.buscarPorId(1L))
                .thenReturn(new ClienteResponseDTO(1L, "João Silva"));

        mockMvc.perform(get("/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.cpf").doesNotExist());

        verify(clienteService).buscarPorId(1L);
    }

    @Test
    void deveAtualizarCliente() throws Exception {
        ClienteRequestDTO request = new ClienteRequestDTO(
                "João Santos", "529.982.247-25"
        );
        when(clienteService.atualizarCliente(1L, request))
                .thenReturn(new ClienteResponseDTO(1L, "João Santos"));

        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "João Santos",
                                  "cpf": "529.982.247-25"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Santos"))
                .andExpect(jsonPath("$.cpf").doesNotExist());

        verify(clienteService).atualizarCliente(1L, request);
    }

    @Test
    void deveExcluirClienteERetornarNoContent() throws Exception {
        mockMvc.perform(delete("/clientes/1"))
                .andExpect(status().isNoContent());

        verify(clienteService).excluirCliente(1L);
    }
}
