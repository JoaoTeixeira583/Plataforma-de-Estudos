package com.estudos.PlataformaEstudos.database.model.anotacao;

import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "anotacoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Anotacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    // para conteudo aceitar texto longos
    @Column(nullable = false,columnDefinition = "TEXT")
    private String conteudo;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "materia_id",nullable = false)
    private Materia materia;
}
