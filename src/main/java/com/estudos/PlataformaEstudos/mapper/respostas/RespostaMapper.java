package com.estudos.PlataformaEstudos.mapper.respostas;

import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.database.model.resposta.Resposta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.dto.resposta.RespostaRequestDto;
import com.estudos.PlataformaEstudos.dto.resposta.RespostaResponseDto;
import org.springframework.stereotype.Component;

@Component
public class RespostaMapper {

    public RespostaResponseDto toDto(Resposta resposta){
        return RespostaResponseDto.builder()
                .id(resposta.getId())
                .conteudo(resposta.getConteudo())
                .nota(resposta.getNota())
                .feedbackIa(resposta.getFeedbackIa())
                .respondidaEm(resposta.getRespondidaEm())
                .revisarEm(resposta.getRevisarEm())
                .perguntaId(resposta.getPergunta().getId())
                .build();
    }

    public Resposta toEntity(RespostaRequestDto respostaRequestDto, Pergunta pergunta, Usuario usuario){
        Resposta resposta = new Resposta();

        resposta.setConteudo(respostaRequestDto.getConteudo());
        resposta.setPergunta(pergunta);
        resposta.setUsuario(usuario);

        return resposta;
    }
}
