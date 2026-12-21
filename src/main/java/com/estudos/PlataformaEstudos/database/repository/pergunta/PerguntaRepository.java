package com.estudos.PlataformaEstudos.database.repository.pergunta;

import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PerguntaRepository extends JpaRepository<Pergunta, Long> {

    List<Pergunta> findByAnotacao_Materia_IdAndAnotacao_Materia_Usuario_Id(Long materiaId,Long usuarioId);

    // verifica se existe alguma pergunta associada a uma anotação específica
    boolean existsByAnotacaoId(Long anotacaoId);

    // buscar a pergunta e verificar se ela pertence ao usuário
    Optional<Pergunta> findByIdAndAnotacaoMateriaUsuarioId(Long perguntaId, Long usuarioId);
}
