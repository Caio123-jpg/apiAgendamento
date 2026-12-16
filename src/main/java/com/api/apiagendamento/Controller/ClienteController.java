package com.api.apiagendamento.Controller;

import com.api.apiagendamento.DTO.cliente.ClienteRequestDTO;
import com.api.apiagendamento.DTO.cliente.ClienteResponseDTO;
import com.api.apiagendamento.Service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    // Cadastrar Cliente
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponseDTO cadastrarCliente(@RequestBody @Valid ClienteRequestDTO dto) {
        return clienteService.cadastrarCliente(dto);
    }

    // Listar Clientes
    @GetMapping
    public List<ClienteResponseDTO> listarClientes() {
        return clienteService.listarClientes();
    }

    // Buscar cliente por Id
    @GetMapping("/{id}")
    public ClienteResponseDTO buscarPorId(@PathVariable Long id) {
        return clienteService.buscarPorId(id);
    }

    // Atualizar Cliente
    @PutMapping("/{id}")
    public ClienteResponseDTO atualizarCliente(@PathVariable Long id, @RequestBody @Valid ClienteRequestDTO dto) {
        return clienteService.atualizarCliente(id, dto);
    }

    // Excluir cliente
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirCliente(@PathVariable Long id){

        clienteService.excluirCliente(id);
    }
}
