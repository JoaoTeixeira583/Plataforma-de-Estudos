package com.estudos.PlataformaEstudos.database.repository.pergunta;

import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerguntaRepository extends JpaRepository<Pergunta, Long> {
}
