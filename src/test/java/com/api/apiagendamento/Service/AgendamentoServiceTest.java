package com.api.apiagendamento.Service;

import com.api.apiagendamento.DTO.agendamento.AgendamentoRequestDTO;
import com.api.apiagendamento.DTO.agendamento.AgendamentoResponseDTO;
import com.api.apiagendamento.Entity.Agendamento;
import com.api.apiagendamento.Entity.Cliente;
import com.api.apiagendamento.Entity.Profissional;
import com.api.apiagendamento.Entity.StatusAgendamento;
import com.api.apiagendamento.Repository.AgendamentoRepository;
import com.api.apiagendamento.Repository.ClienteRepository;
import com.api.apiagendamento.Repository.ProfissionalRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @InjectMocks
    private AgendamentoService agendamentoService;

    private Cliente cliente;
    private Profissional profissional;

    @BeforeEach
    void configurarCenario(){
        cliente = mock(Cliente.class);
        profissional = mock(Profissional.class);
    }

    // Criação dos testes
    @Test
    @DisplayName("Deve criar um agendamento válido com sucesso!")
    void deveCriarAgendamentoComSucesso(){

        AgendamentoRequestDTO dto = criarRequestValido();

        prepararCenarioSemConflitos();
        prepararIdsEntidades();
        prepararNomesParaResposta();

        when(agendamentoRepository.save(any(Agendamento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AgendamentoResponseDTO resultado = agendamentoService.criarAgendamento(dto);

        assertNotNull(resultado);
        assertEquals(1L, resultado.idCliente());
        assertEquals(1L, resultado.idProfissional());
        assertEquals(dto.inicio(), resultado.inicio());
        assertEquals(dto.fim(), resultado.fim());
        assertEquals(StatusAgendamento.AGENDADO,
                resultado.statusAgendamento());

        verify(agendamentoRepository).save(any(Agendamento.class));
    }

    @Test
    @DisplayName("Não deve criar agendamento para cliente inexistente!")
    void naoDeveCriarAgendamentoParaClienteInexistente(){

        AgendamentoRequestDTO dto = criarRequestValido();

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve criar agendamento para profissional inexistente!")
    void naoDeveCriarAgendamentoParaProfissionalInexistente(){

        AgendamentoRequestDTO dto = criarRequestValido();

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verify(agendamentoRepository, never()).save(any());
    }

    // Testes de horários

    @Test
    @DisplayName("Não deve aceitar duração inferior a 30 minutos")
    void naoDeveAceitarDuracaoInferiorAMinima() {

        LocalDateTime inicio = LocalDateTime.now()
                .plusDays(3)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        AgendamentoRequestDTO dto = new AgendamentoRequestDTO(
                inicio,
                inicio.plusMinutes(15),
                1L,
                1L
        );

        assertThrows(IllegalArgumentException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verifyNoInteractions(clienteRepository);
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve aceitar agendamento antes das 08:00")
    void naoDeveAceitarHorarioAntesDaAbertura() {

        LocalDateTime inicio = LocalDateTime.now()
                .plusDays(3)
                .withHour(7)
                .withMinute(30)
                .withSecond(0)
                .withNano(0);

        AgendamentoRequestDTO dto = new AgendamentoRequestDTO(
                inicio,
                inicio.plusMinutes(30),
                1L,
                1L
        );

        assertThrows(IllegalArgumentException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verifyNoInteractions(clienteRepository);
    }

    @Test
    @DisplayName("Não deve aceitar agendamento depois das 18:00")
    void naoDeveAceitarHorarioDepoisDoFechamento() {

        LocalDateTime inicio = LocalDateTime.now()
                .plusDays(3)
                .withHour(17)
                .withMinute(45)
                .withSecond(0)
                .withNano(0);

        AgendamentoRequestDTO dto = new AgendamentoRequestDTO(
                inicio,
                inicio.plusMinutes(30),
                1L,
                1L
        );

        assertThrows(IllegalArgumentException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verifyNoInteractions(clienteRepository);
    }

    @Test
    @DisplayName("Não deve aceitar atendimento que termina em outro dia")
    void naoDeveAceitarAtendimentoEmDiasDiferentes() {
        LocalDateTime inicio = LocalDateTime.now()
                .plusDays(3)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        AgendamentoRequestDTO dto = new AgendamentoRequestDTO(
                inicio,
                inicio.plusDays(1),
                1L,
                1L
        );

        assertThrows(IllegalArgumentException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verifyNoInteractions(clienteRepository);
    }

    @Test
    @DisplayName("Não deve aceitar agendamento com menos de 24 horas de antecedência")
    void naoDeveAceitarAgendamentoSemAntecedenciaMinima() {

        LocalDateTime inicio = LocalDateTime.now().plusHours(12);

        AgendamentoRequestDTO dto = new AgendamentoRequestDTO(
                inicio,
                inicio.plusMinutes(30),
                1L,
                1L
        );

        assertThrows(IllegalArgumentException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verifyNoInteractions(clienteRepository);
    }

    @Test
    @DisplayName("Não deve aceitar agendamento no passado")
    void naoDeveAceitarAgendamentoNoPassado() {
        LocalDateTime inicio = LocalDateTime.now()
                .minusDays(1)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        AgendamentoRequestDTO dto = new AgendamentoRequestDTO(
                inicio,
                inicio.plusMinutes(30),
                1L,
                1L
        );

        assertThrows(IllegalArgumentException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verifyNoInteractions(clienteRepository);
    }

    // Teste de limite de agendamento
    @Test
    @DisplayName("Não deve permitir mais de dois agendamentos ativos por cliente")
    void naoDevePermitirDoisAgendamentosAtivos(){
        AgendamentoRequestDTO dto = criarRequestValido();

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.of(profissional));

        when(cliente.getId()).thenReturn(1L);
        when(agendamentoRepository.countByCliente_IdAndStatusAgendamento(
                1L, StatusAgendamento.AGENDADO
        )).thenReturn(2L);

        assertThrows(IllegalStateException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verify(agendamentoRepository, never()).save(any());
    }

    // Testes de conflito de horários
    @Test
    @DisplayName("Não deve permitir conflito de horário do profissional")
    void naoDevePermitirConflitoDeHorarioDoProfissional() {

        AgendamentoRequestDTO dto = criarRequestValido();

        prepararEntidadesEncontradas();
        when(agendamentoRepository.countByCliente_IdAndStatusAgendamento(
                1L, StatusAgendamento.AGENDADO
        )).thenReturn(0L);

        when(agendamentoRepository
                .existsByProfissional_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
                        eq(1L),
                        eq(StatusAgendamento.AGENDADO),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)
                )).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Não deve permitir conflito de horário do cliente")
    void naoDevePermitirConflitoDeHorarioDoCliente() {

        AgendamentoRequestDTO dto = criarRequestValido();

        prepararEntidadesEncontradas();
        when(agendamentoRepository.countByCliente_IdAndStatusAgendamento(
                1L, StatusAgendamento.AGENDADO
        )).thenReturn(0L);

        when(agendamentoRepository
                .existsByProfissional_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
                        eq(1L),
                        eq(StatusAgendamento.AGENDADO),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)
                )).thenReturn(false);

        when(agendamentoRepository
                .existsByCliente_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
                        eq(1L),
                        eq(StatusAgendamento.AGENDADO),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)
                )).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> agendamentoService.criarAgendamento(dto));

        verify(agendamentoRepository, never()).save(any());
    }

    // Testes de cancelamento
    @Test
    @DisplayName("Deve cancelar um agendamento futuro")
    void deveCancelarAgendamentoFuturo() {

        LocalDateTime inicio = LocalDateTime.now()
                .plusDays(3)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        Agendamento agendamento = new Agendamento(
                cliente,
                profissional,
                inicio,
                inicio.plusMinutes(30)
        );

        prepararIdsEntidades();
        prepararNomesParaResposta();
        when(agendamentoRepository.findById(1L))
                .thenReturn(Optional.of(agendamento));

        AgendamentoResponseDTO resultado =
                agendamentoService.cancelarAgendamento(1L);

        assertEquals(StatusAgendamento.CANCELADO,
                resultado.statusAgendamento());
    }

    @Test
    @DisplayName("Não deve cancelar com menos de 24 horas de antecedência")
    void naoDeveCancelarComMenosDe24HorasDeAntecedencia() {
        LocalDateTime inicio = LocalDateTime.now().plusHours(12);
        Agendamento agendamento = new Agendamento(
                cliente,
                profissional,
                inicio,
                inicio.plusMinutes(30)
        );

        when(agendamentoRepository.findById(1L))
                .thenReturn(Optional.of(agendamento));

        assertThrows(IllegalStateException.class,
                () -> agendamentoService.cancelarAgendamento(1L));

        assertEquals(StatusAgendamento.AGENDADO,
                agendamento.getStatusAgendamento());
    }

    @Test
    @DisplayName("Não deve cancelar um agendamento que já começou")
    void naoDeveCancelarAgendamentoIniciado() {

        LocalDateTime inicio = LocalDateTime.now().minusHours(1);

        Agendamento agendamento = new Agendamento(
                cliente,
                profissional,
                inicio,
                inicio.plusMinutes(30)
        );

        when(agendamentoRepository.findById(1L))
                .thenReturn(Optional.of(agendamento));

        assertThrows(IllegalStateException.class,
                () -> agendamentoService.cancelarAgendamento(1L));
    }

    // Testes de busca
    @Test
    @DisplayName("Deve encontrar um agendamento pelo ID")
    void deveBuscarAgendamentoPorId() {

        LocalDateTime inicio = LocalDateTime.now()
                .plusDays(3)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        Agendamento agendamento = new Agendamento(
                cliente,
                profissional,
                inicio,
                inicio.plusMinutes(30)
        );

        prepararIdsEntidades();
        prepararNomesParaResposta();
        when(agendamentoRepository.findById(1L))
                .thenReturn(Optional.of(agendamento));

        AgendamentoResponseDTO resultado =
                agendamentoService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(inicio, resultado.inicio());
        assertEquals(1L, resultado.idCliente());
    }

    @Test
    @DisplayName("Deve lançar exceção quando o agendamento não existir")
    void naoDeveBuscarAgendamentoInexistente() {

        when(agendamentoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> agendamentoService.buscarPorId(99L));
    }

    // métodos auxilares da classe de teste
    private AgendamentoRequestDTO criarRequestValido() {

        LocalDateTime inicio = LocalDateTime.now()
                .plusDays(3)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        return new AgendamentoRequestDTO(
                inicio,
                inicio.plusMinutes(30),
                1L,
                1L
        );
    }

    private void prepararCenarioSemConflitos() {
        prepararEntidadesEncontradas();

        when(agendamentoRepository.countByCliente_IdAndStatusAgendamento(
                1L, StatusAgendamento.AGENDADO
        )).thenReturn(0L);

        when(agendamentoRepository
                .existsByProfissional_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
                        eq(1L),
                        eq(StatusAgendamento.AGENDADO),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)
                )).thenReturn(false);

        when(agendamentoRepository
                .existsByCliente_IdAndStatusAgendamentoAndInicioLessThanAndFimGreaterThan(
                        eq(1L),
                        eq(StatusAgendamento.AGENDADO),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)
                )).thenReturn(false);
    }

    private void prepararEntidadesEncontradas() {

        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(cliente));

        when(profissionalRepository.findById(1L))
                .thenReturn(Optional.of(profissional));

        prepararIdsEntidades();
    }

    private void prepararIdsEntidades() {
        when(cliente.getId()).thenReturn(1L);
        when(profissional.getId()).thenReturn(1L);
    }

    private void prepararNomesParaResposta() {
        when(cliente.getNome()).thenReturn("João");
        when(profissional.getNome()).thenReturn("Carlos");
    }
}
