package com.estudos.PlataformaEstudos.database.repository.materia;

import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MateriaRepository extends JpaRepository<Materia, Long> {

    //busca as materias pelo o id do usuario
    List<Materia> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndNomeIgnoreCase(Long usuarioId,String nome);

    boolean existsByIdAndUsuarioId(Long materiaId,Long usuarioId);

    // verificar se alguma matéria utiliza essa categoria.
    boolean existsByCategoriaId(Long categoriaId);

    Optional<Materia> findByIdAndUsuarioId(Long materiaId, Long usuarioId);

    // buscar todas as matérias de um usuário que pertencem a uma categoria específica
    List<Materia> findByUsuarioIdAndCategoriaId(Long usuarioId, Long categoriaId);
}
