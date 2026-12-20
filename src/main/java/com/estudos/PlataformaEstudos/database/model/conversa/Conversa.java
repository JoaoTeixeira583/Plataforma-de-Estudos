package com.estudos.PlataformaEstudos.database.model.conversa;

import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "conversas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Conversa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "usuario_id",nullable = false)
    private Usuario usuario;


    private LocalDateTime criadaEm;
    private LocalDateTime atualizadaEm;

    // roda antes de uma entidade ser inserida
    @PrePersist
    public void prepararParaCriacao(){
        this.criadaEm = LocalDateTime.now();
        this.atualizadaEm = LocalDateTime.now();
    }

    // roda antes de uma entidade existente ser atualizada
    @PreUpdate
    public void prepararParaAtualizacao(){
        this.atualizadaEm = LocalDateTime.now();
    }
}
