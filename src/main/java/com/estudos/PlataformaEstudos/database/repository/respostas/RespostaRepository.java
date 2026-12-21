package com.estudos.PlataformaEstudos.database.repository.respostas;

import com.estudos.PlataformaEstudos.database.model.resposta.Resposta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RespostaRepository extends JpaRepository<Resposta, Long>{

    // método para buscar as tentativas da matéria pertencentes ao usuário autenticado
    List<Resposta> findByPergunta_Anotacao_Materia_IdAndPergunta_Anotacao_Materia_Usuario_Id(Long materiaId, Long usuarioId);

    // verificar se alguma resposta está vinculada à pergunta.
    boolean existsByPerguntaId(Long perguntaId);
}
