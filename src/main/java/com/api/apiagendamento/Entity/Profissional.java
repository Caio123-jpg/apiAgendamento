package com.api.apiagendamento.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.internal.util.StringHelper;

@Entity
@Table(name =  "Profissional")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório!")
    @Column(name =  "nome", nullable = false, length = 120)
    private String nome;

    @NotBlank(message = "Informe a sua profissão!")
    @Column(name =  "tipo_profissional", nullable = false, length = 120)
    private String tipoProfissional;

    public Profissional(String nome, String tipoProfissional){
        this.nome = nome;
        this.tipoProfissional = tipoProfissional;
    }

    public void atualizarDados(String nome, String tipoProfissional){
        this.nome = nome;
        this.tipoProfissional = tipoProfissional;
    }
}
