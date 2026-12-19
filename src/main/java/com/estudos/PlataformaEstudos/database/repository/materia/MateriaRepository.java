package com.estudos.PlataformaEstudos.database.repository.materia;

import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MateriaRepository extends JpaRepository<Materia, Long> {

    //busca as materias pelo o id do usuario
    List<Materia> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndNomeIgnoreCase(Long usuarioId,String nome);

    boolean existsByIdAndUsuarioId(Long materiaId,Long usuarioId);
}
