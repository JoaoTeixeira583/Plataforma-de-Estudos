package com.estudos.PlataformaEstudos.database.model.pergunta;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaNivel;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaTipo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "perguntas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pergunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String enunciado;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PerguntaNivel nivel;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PerguntaTipo tipo;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String respostaEsperada;

    // tornar a relação obrigatória
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "anotacao_id",nullable = false)
    private Anotacao anotacao;
}
