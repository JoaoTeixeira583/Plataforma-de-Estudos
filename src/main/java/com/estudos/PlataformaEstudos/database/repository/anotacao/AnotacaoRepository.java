package com.estudos.PlataformaEstudos.database.repository.anotacao;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnotacaoRepository extends JpaRepository<Anotacao,Long> {

    // busca todas as anotações das matérias pertencentes ao usuário.
    List<Anotacao> findByMateria_Usuario_Id(Long usuario_id);

    // verficar se existe alguma anotação vinculada a uma matéria.
    boolean existsByMateriaId(Long materiaId);

    // busca todas as anotações de uma matéria específica pertencente a um usuário específico.
    List<Anotacao> findByMateriaIdAndMateriaUsuarioId(Long materiaId, Long usuarioId);

    // busca uma anotação específica de uma matéria específica pertencente a um usuário específico.
    Optional<Anotacao> findByIdAndMateriaUsuarioId(Long anotacaoId, Long usuarioId);
}
