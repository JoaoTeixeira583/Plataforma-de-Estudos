package com.estudos.PlataformaEstudos.mapper.conversa;


import com.estudos.PlataformaEstudos.database.model.conversa.MensagemChat;
import com.estudos.PlataformaEstudos.dto.conversa.HistoricoMensagemResponseDto;
import com.estudos.PlataformaEstudos.dto.conversa.MensagemChatResponseDto;
import org.springframework.stereotype.Component;

@Component
public class MensagemMapper {

    public MensagemChatResponseDto toDto(MensagemChat mensagemChat){
        return MensagemChatResponseDto.builder()
                .conversaId(mensagemChat.getConversa().getId())
                .resposta(mensagemChat.getConteudo())
                .criadaEm(mensagemChat.getCriadaEm())
                .build();
    }

    public HistoricoMensagemResponseDto toHistoricoDto(MensagemChat mensagemChat){
        return HistoricoMensagemResponseDto.builder()
                .id(mensagemChat.getId())
                .conteudo(mensagemChat.getConteudo())
                .papel(mensagemChat.getPapel())
                .criadaEm(mensagemChat.getCriadaEm())
                .build();
    }
}
