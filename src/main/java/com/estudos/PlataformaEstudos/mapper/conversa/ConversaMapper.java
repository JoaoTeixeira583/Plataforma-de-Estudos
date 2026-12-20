package com.estudos.PlataformaEstudos.mapper.conversa;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.conversa.Conversa;
import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.dto.conversa.ConversaResponseDto;
import com.estudos.PlataformaEstudos.dto.conversa.MensagemChatRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaGeradaDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaResponseDto;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaNivel;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaTipo;
import org.springframework.stereotype.Component;

@Component
public class ConversaMapper {

    public ConversaResponseDto toDto(Conversa conversa){
        return ConversaResponseDto.builder()
                .id(conversa.getId())
                .titulo(conversa.getTitulo())
                .criadaEm(conversa.getCriadaEm())
                .atualizadaEm(conversa.getAtualizadaEm())
                .build();
    }
}
