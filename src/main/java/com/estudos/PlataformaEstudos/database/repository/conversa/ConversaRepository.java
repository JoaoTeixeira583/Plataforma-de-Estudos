package com.estudos.PlataformaEstudos.database.repository.conversa;

import com.estudos.PlataformaEstudos.database.model.conversa.Conversa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversaRepository extends JpaRepository<Conversa, Long> {

    // busca a conversa com o usuario autenticado
    Optional<Conversa> findByIdAndUsuarioId(Long conversaId, Long usuarioId);

    // busca a lista de conversas do usuário autenticado ordenadas pela data de atualização
    List<Conversa> findByUsuarioIdOrderByAtualizadaEmDesc(Long usuarioId);
}
