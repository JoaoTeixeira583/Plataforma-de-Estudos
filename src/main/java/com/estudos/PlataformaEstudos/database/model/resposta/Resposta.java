package com.estudos.PlataformaEstudos.database.model.resposta;

import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "respostas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Resposta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String conteudo;

    @Column(nullable = false)
    @Min(0)
    @Max(100)
    private Integer nota;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String feedbackIa;
    @Column(nullable = false)
    private LocalDateTime respondidaEm;

    private LocalDateTime revisarEm;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "pergunta_id", nullable = false)
    private Pergunta pergunta;
}
