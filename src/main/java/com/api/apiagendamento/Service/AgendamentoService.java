package com.api.apiagendamento.Service;

import com.api.apiagendamento.DTO.agendamento.AgendamentoRequestDTO;
import com.api.apiagendamento.DTO.agendamento.AgendamentoResponseDTO;
import com.api.apiagendamento.DTO.cliente.ClienteResponseDTO;
import com.api.apiagendamento.Entity.Agendamento;
import com.api.apiagendamento.Entity.Cliente;
import com.api.apiagendamento.Entity.Profissional;
import com.api.apiagendamento.Entity.StatusAgendamento;
import com.api.apiagendamento.Repository.AgendamentoRepository;
import com.api.apiagendamento.Repository.ClienteRepository;
import com.api.apiagendamento.Repository.ProfissionalRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final ClienteRepository clienteRepository;
    private final ProfissionalRepository profissionalRepository;


    // métodos públicos
    @Transactional
    public AgendamentoResponseDTO criarAgendamento (
            AgendamentoRequestDTO dto
    ) {
        validarHorario(dto.inicio(), dto.fim());

        validarAntecedencia(dto.inicio());

        Cliente cliente = clienteRepository.findById(dto.idCliente())
                .orElseThrow(() ->
        new EntityNotFoundException("Cliente não encontrado."));

        Profissional profissional = profissionalRepository.findById(dto.idProfissional())
                .orElseThrow(() ->
                        new EntityNotFoundException("Profissional não encontrado."));

        validarLimiteCliente(cliente.getId());

        validarDisponibilidade(
                cliente.getId(),
                profissional.getId(),
                dto.inicio(),
                dto.fim()
        );

        Agendamento agendamento = new Agendamento(
                cliente,
                profissional,
                dto.inicio(),
                dto.fim()
        );

        Agendamento salvo = agendamentoRepository.save(agendamento);

        return new AgendamentoResponseDTO(salvo);
    }

    @Transactional
    public List<AgendamentoResponseDTO> listarAgendamentos(){

        return agendamentoRepository.findAll()
                .stream()
                .map(AgendamentoResponseDTO::new)
                .toList();
    }

    @Transactional
    public AgendamentoResponseDTO cancelarAgendamento (
            Long id
    ) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Agendamento não encontrado."));

        if (agendamento.getStatusAgendamento() != StatusAgendamento.AGENDADO) {
            throw new IllegalStateException(
                    "Somente agendamentos ativos podem ser cancelados."
            );
        }

        LocalDateTime agora = LocalDateTime.now();

        if (!agendamento.getInicio().isAfter(agora)) {
            throw new IllegalStateException(
                    "Não é possível cancelar um atendimento que já começou."
            );
        }

        if (agendamento.getInicio().isBefore(agora.plusHours(24))) {
            throw new IllegalStateException(
                    "O cancelamento deve ser realizado com pelo menos 24 horas de antecedência."
            );
        }

        agendamento.cancelar();

        return new AgendamentoResponseDTO(agendamento);
    }

    @Transactional
    public AgendamentoResponseDTO buscarPorId(
            Long id
    ) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Agendamento não encontrado."));

        return new AgendamentoResponseDTO(agendamento);
    }

    // métodos privados
    private void validarHorario(LocalDateTime inicio, LocalDateTime fim) {

        LocalTime horarioAbertura = LocalTime.of(8, 0);
        LocalTime horarioFechamento = LocalTime.of(18, 0);

        if (!fim.isAfter(inicio)) {
            throw new IllegalArgumentException(
                    "O horário de término deve ser posterior ao início."
            );
        }

        if (!inicio.toLocalDate().equals(fim.toLocalDate())) {
            throw new IllegalArgumentException(
                    "O atendimento deve começar e terminar no mesmo dia."
            );
        }

        if (inicio.toLocalTime().isBefore(horarioAbertura)) {
            throw new IllegalArgumentException(
                    "Os atendimentos começam a partir das 08:00."
            );
        }

        if (fim.toLocalTime().isAfter(horarioFechamento)) {
            throw new IllegalArgumentException(
                    "Os atendimentos devem terminar até as 18:00."
            );
        }

        long duracao = Duration.between(inicio, fim).toMinutes();

        if (duracao < 30) {
            throw new IllegalArgumentException(
                    "A duração mínima de um atendimento é de 30 minutos."
            );
        }
    }

    private void validarAntecedencia(LocalDateTime inicio) {
        LocalDateTime agora = LocalDateTime.now();

        if (!inicio.isAfter(agora)) {
            throw new IllegalArgumentException(
                    "Não é possível agendar um atendimento no passado."
            );
        }

        if (inicio.isBefore(agora.plusHours(24))) {
            throw new IllegalArgumentException(
                    "O agendamento deve ser realizado com pelo menos 24 horas de antecedência."
            );
        }
    }

    private void validarDisponibilidade(
            Long idCliente,
            Long idProfissional,
            LocalDateTime inicio,
            LocalDateTime fim
    ) {

        boolean conflitoProfissional = agendamentoRepository
                .existsByProfissional_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
                        idProfissional,
                        StatusAgendamento.AGENDADO,
                        fim,
                        inicio
                );

        if (conflitoProfissional) {
            throw new IllegalStateException(
                    "O profissional já possui um agendamento nesse horário."
            );
        }

        boolean conflitoCliente = agendamentoRepository
                .existsByCliente_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
                        idCliente,
                        StatusAgendamento.AGENDADO,
                        fim,
                        inicio
                );

        if (conflitoCliente) {
            throw new IllegalStateException(
                    "O cliente já possui um agendamento nesse horário."
            );
        }
    }

    private void validarLimiteCliente(Long idCliente){
        long quantidadeAtiva = agendamentoRepository
                .countByCliente_IdAndStatusAgendamento(
                        idCliente,
                        StatusAgendamento.AGENDADO
                );

        if (quantidadeAtiva >= 2) {
            throw new IllegalStateException(
                    "O cliente já possui o limite máximo de 2 agendamentos ativos."
            );
        }
    }


}
