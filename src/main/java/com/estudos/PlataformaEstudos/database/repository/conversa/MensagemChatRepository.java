package com.estudos.PlataformaEstudos.database.repository.conversa;

import com.estudos.PlataformaEstudos.database.model.conversa.MensagemChat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensagemChatRepository extends JpaRepository<MensagemChat,Long>{

    // carregar o historico da conversa em ordem cronologica
    List<MensagemChat> findByConversaIdOrderByCriadaEmAsc(Long conversaId);

    // excluir mensagens de uma conversa
    void deleteByConversaId(Long conversaId);

}
