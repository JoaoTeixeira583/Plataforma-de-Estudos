package com.estudos.PlataformaEstudos.database.model.conversa;

import com.estudos.PlataformaEstudos.enums.conversa.PapelMensagem;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "mensagens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MensagemChat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,columnDefinition = "TEXT")
    private String conteudo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PapelMensagem papel;

    private LocalDateTime criadaEm;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "conversa_id",nullable = false)
    private Conversa conversa;

    @PrePersist
    public void prePersist(){
        this.criadaEm = LocalDateTime.now();
    }
}
