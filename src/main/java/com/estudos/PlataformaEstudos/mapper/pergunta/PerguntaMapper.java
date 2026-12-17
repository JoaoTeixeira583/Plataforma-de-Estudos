package com.estudos.PlataformaEstudos.mapper.pergunta;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaResponseDto;
import org.springframework.stereotype.Component;

@Component
public class PerguntaMapper {

    public PerguntaResponseDto toDto(Pergunta pergunta, Anotacao anotacao){
        return PerguntaResponseDto.builder()
                .id(pergunta.getId())
                .enunciado(pergunta.getEnunciado())
                .nivel(pergunta.getNivel())
                .tipo(pergunta.getTipo())
                .anotacaoId(anotacao.getId())
                .build();
    }

    public Pergunta toEntity(PerguntaRequestDto perguntaRequestDto,Anotacao anotacao){
        Pergunta pergunta = new Pergunta();

        pergunta.setEnunciado(perguntaRequestDto.getEnunciado());
        pergunta.setNivel(perguntaRequestDto.getNivel());
        pergunta.setTipo(perguntaRequestDto.getTipo());
        pergunta.setRespostaEsperada(perguntaRequestDto.getRespostaEsperada());
        pergunta.setAnotacao(anotacao);

        return pergunta;
    }
}
