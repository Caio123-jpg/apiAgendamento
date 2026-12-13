package com.api.apiagendamento.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "Agendamentos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Agendamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_profissional", nullable = false)
    private Profissional profissional;

    @Column(name = "inicio", nullable = false)
    private LocalDateTime inicio;

    @Column(name =  "fim", nullable = false)
    private LocalDateTime fim;

    @CreationTimestamp
    @Column(name = "data_de_registro", nullable = false, updatable = false)
    private LocalDateTime dataDeRegistro;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusAgendamento statusAgendamento = StatusAgendamento.AGENDADO;

    public Agendamento(
            Cliente cliente,
            Profissional profissional,
            LocalDateTime inicio,
            LocalDateTime fim
    ) {
        this.cliente = cliente;
        this.profissional = profissional;
        this.inicio = inicio;
        this.fim = fim;
    }

    public void cancelar(){
        this.statusAgendamento = statusAgendamento.CANCELADO;
    }
}
