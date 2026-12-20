package com.estudos.PlataformaEstudos.database.repository.anotacao;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnotacaoRepository extends JpaRepository<Anotacao,Long> {

    // busca todas as anotações das matérias pertencentes ao usuário.
    List<Anotacao> findByMateria_Usuario_Id(Long usuario_id);
}
