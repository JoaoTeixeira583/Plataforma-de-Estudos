package com.estudos.PlataformaEstudos.mapper.pergunta;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaGeradaDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaResponseDto;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaNivel;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaTipo;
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

    public Pergunta toEntityGerada(PerguntaGeradaDto dto,
                                   Anotacao anotacao,
                                   PerguntaNivel nivel,
                                   PerguntaTipo tipo
                                   ){
        Pergunta pergunta = new Pergunta();

        pergunta.setEnunciado(dto.getEnunciado());
        pergunta.setRespostaEsperada(dto.getRespostaEsperada());
        pergunta.setNivel(nivel);
        pergunta.setTipo(tipo);
        pergunta.setAnotacao(anotacao);

        return pergunta;
    }
}
