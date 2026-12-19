package com.estudos.PlataformaEstudos.database.model.usuario;

import com.estudos.PlataformaEstudos.enums.perfil.Perfil;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;
    @Column(nullable = false,unique = true)
    private String email;
    @Column(nullable = false)
    private String senha;

    @NotNull
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Perfil perfil;
}
