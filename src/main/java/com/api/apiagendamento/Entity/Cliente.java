package com.api.apiagendamento.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.UniqueElements;
import org.hibernate.validator.constraints.br.CPF;

@Entity
@Table(name =  "Cliente")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message =  "Nome é obrigatório!")
    @Column(name = "nome", nullable = false, length = 120)
    private String nome;

    @NotBlank(message = "CPF é obrigatório!")
    @CPF(message = "CPF é inválido")
    @Column(name =  "CPF", nullable = false, unique = true, length = 14)
    private String cpf;

}
