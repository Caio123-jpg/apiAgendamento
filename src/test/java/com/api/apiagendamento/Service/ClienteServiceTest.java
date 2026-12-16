package com.api.apiagendamento.Service;

import com.api.apiagendamento.DTO.cliente.ClienteRequestDTO;
import com.api.apiagendamento.DTO.cliente.ClienteResponseDTO;
import com.api.apiagendamento.Entity.Cliente;
import com.api.apiagendamento.Repository.ClienteRepository;
import com.api.apiagendamento.Repository.AgendamentoRepository;

import jakarta.persistence.EntityNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @InjectMocks
    private ClienteService clienteService;

    // Teste de cadastro
    @Test
    void deveCadastrarClienteComSucesso() {

        ClienteRequestDTO dto = new ClienteRequestDTO(
                "João Silva",
                "529.982.247-25"
        );

        when(clienteRepository.existsByCpf(dto.cpf())).thenReturn(false);

        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente cliente = invocation.getArgument(0);
            return cliente;
        });

        ClienteResponseDTO resposta = clienteService.cadastrarCliente(dto);

        assertNotNull(resposta);
        assertEquals(new ClienteResponseDTO(null, "João Silva"), resposta);

        verify(clienteRepository).existsByCpf(dto.cpf());
        verify(clienteRepository).save(any(Cliente.class));
    }


    // Teste que impede cpf duplicado
    @Test
    void naoDeveCadastrarClienteComCpfDuplicado() {

        ClienteRequestDTO dto = new ClienteRequestDTO(
                "João Silva",
                "529.982.247-25"
        );

        when(clienteRepository.existsByCpf(dto.cpf())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                clienteService.cadastrarCliente(dto)
        );

        verify(clienteRepository, never()).save(any(Cliente.class));
    }


    //Listar clientes
    @Test
    void deveListarClientes() {

        List<Cliente> clientes = List.of(
                new Cliente("João Silva", "529.982.247-25"),
                new Cliente("Maria Souza", "111.444.777-35")
        );

        when(clienteRepository.findAll()).thenReturn(clientes);

        List<ClienteResponseDTO> resposta = clienteService.listarClientes();

        assertEquals(2, resposta.size());
        assertEquals("João Silva", resposta.get(0).nome());
        assertEquals("Maria Souza", resposta.get(1).nome());

        verify(clienteRepository).findAll();
    }


    // Buscar cliente por id
    @Test
    void deveBuscarClientePorId() {

        Long id = 1L;

        Cliente cliente = new Cliente("João Silva", "529.982.247-25");

        when(clienteRepository.findById(id)).thenReturn(Optional.of(cliente));

        ClienteResponseDTO resposta = clienteService.buscarPorId(id);

        assertNotNull(resposta);
        assertEquals("João Silva", resposta.nome());

        verify(clienteRepository).findById(id);
    }


    // Impedir busca de cliente inexistente
    @Test
    void naoDeveBuscarClienteInexistente() {

        Long id = 1L;

        when(clienteRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () ->
                clienteService.buscarPorId(id)
        );

        verify(clienteRepository).findById(id);
    }


    // Atualizar cliente com sucesso
    @Test
    void deveAtualizarClienteComSucesso() {

        Long id = 1L;

        Cliente cliente = new Cliente("João Silva", "529.982.247-25");

        ClienteRequestDTO dto = new ClienteRequestDTO(
                "João Santos",
                "529.982.247-25"
        );

        when(clienteRepository.findById(id)).thenReturn(Optional.of(cliente));

        ClienteResponseDTO resposta = clienteService.atualizarCliente(id, dto);

        assertEquals("João Santos", resposta.nome());

        verify(clienteRepository).findById(id);
        verify(clienteRepository, never()).existsByCpf(anyString());
    }


    // Impedir atualização com cpf duplicado
    @Test
    void naoDeveAtualizarClienteComCpfDuplicado() {

        Long id = 1L;

        Cliente cliente = new Cliente("João Silva", "529.982.247-25");

        ClienteRequestDTO dto = new ClienteRequestDTO(
                "João Santos",
                "111.444.777-35"
        );

        when(clienteRepository.findById(id)).thenReturn(Optional.of(cliente));
        when(clienteRepository.existsByCpf(dto.cpf())).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                clienteService.atualizarCliente(id, dto)
        );

        assertEquals("João Silva", cliente.getNome());

        verify(clienteRepository).existsByCpf(dto.cpf());
    }


    // Excluir cliente sem agendamento com sucesso
    @Test
    void deveExcluirClienteSemAgendamentos() {

        Long id = 1L;

        Cliente cliente = new Cliente("João Silva", "529.982.247-25");

        when(clienteRepository.findById(id)).thenReturn(Optional.of(cliente));
        when(agendamentoRepository.existsByCliente_Id(id)).thenReturn(false);

        assertDoesNotThrow(() -> clienteService.excluirCliente(id));

        verify(clienteRepository).delete(cliente);
    }


    // Impedir exclusão de cliente com agendamento
    @Test
    void naoDeveExcluirClienteComAgendamentos() {

        Long id = 1L;

        Cliente cliente = new Cliente("João Silva", "529.982.247-25");

        when(clienteRepository.findById(id)).thenReturn(Optional.of(cliente));
        when(agendamentoRepository.existsByCliente_Id(id)).thenReturn(true);

        assertThrows(IllegalStateException.class, () ->
                clienteService.excluirCliente(id)
        );

        verify(clienteRepository, never()).delete(any(Cliente.class));
    }
}
