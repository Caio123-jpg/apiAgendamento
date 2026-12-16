package com.api.apiagendamento.Service;

import com.api.apiagendamento.DTO.cliente.ClienteRequestDTO;
import com.api.apiagendamento.DTO.cliente.ClienteResponseDTO;
import com.api.apiagendamento.Entity.Cliente;
import com.api.apiagendamento.Repository.AgendamentoRepository;
import com.api.apiagendamento.Repository.ClienteRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final AgendamentoRepository agendamentoRepository;

    @Transactional
    public ClienteResponseDTO buscarPorId(Long id) {

        Cliente cliente = buscarEntidadePorId(id);

        return new ClienteResponseDTO(cliente);
    }

    @Transactional
    public ClienteResponseDTO cadastrarCliente (ClienteRequestDTO dto){

        if (clienteRepository.existsByCpf(dto.cpf())) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com esse CPF.");
        }

        Cliente cliente = new Cliente(
                dto.nome(),
                dto.cpf()
        );

        Cliente salvo = clienteRepository.save(cliente);

        return new ClienteResponseDTO(salvo);
    }

    @Transactional
    public List<ClienteResponseDTO> listarClientes(){

        return clienteRepository.findAll()
                .stream()
                .map(ClienteResponseDTO::new)
                .toList();
    }

    @Transactional
    public ClienteResponseDTO atualizarCliente(Long id, ClienteRequestDTO dto){
        Cliente cliente = buscarEntidadePorId(id);

        if (!cliente.getCpf().equals(dto.cpf())
                && clienteRepository.existsByCpf(dto.cpf())) {

            throw new IllegalArgumentException("CPF já cadastrado!");
        }

        cliente.atualizarDados(dto.nome(), dto.cpf());

        return new ClienteResponseDTO(cliente);
    }

    @Transactional
    public void excluirCliente(Long id){
        Cliente cliente = buscarEntidadePorId(id);

        if (agendamentoRepository.existsByCliente_Id(id)){
            throw new IllegalStateException("Não é possível excluir um cliente que possui um agendamento registrado!");
        }

        clienteRepository.delete(cliente);
    }

    private Cliente buscarEntidadePorId(Long id) {

        return clienteRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Cliente não encontrado!")
                );
    }

}
