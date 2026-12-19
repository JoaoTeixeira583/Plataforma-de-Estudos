package com.estudos.PlataformaEstudos.database.repository.pergunta;

import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PerguntaRepository extends JpaRepository<Pergunta, Long> {

    List<Pergunta> findByAnotacao_Materia_IdAndAnotacao_Materia_Usuario_Id(Long materiaId,Long usuarioId);
}
