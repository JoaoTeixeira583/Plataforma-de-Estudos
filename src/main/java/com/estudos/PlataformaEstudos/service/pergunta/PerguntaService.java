package com.estudos.PlataformaEstudos.service.pergunta;


import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.pergunta.PerguntaRepository;
import com.estudos.PlataformaEstudos.dto.pergunta.*;
import com.estudos.PlataformaEstudos.exception.FalhaGeracaoPerguntasException;
import com.estudos.PlataformaEstudos.exception.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.pergunta.PerguntaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PerguntaService {

    private final PerguntaRepository perguntaRepository;
    private final AnotacaoRepository anotacaoRepository;
    private final PerguntaMapper perguntaMapper;
    private final PerguntaIaService perguntaIaService;

    public PerguntaResponseDto salvar(PerguntaRequestDto perguntaRequestDto){
        Anotacao anotacao = anotacaoRepository.findById(perguntaRequestDto.getAnotacaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Anotação não encontrada."));

        Pergunta pergunta = perguntaRepository.save(perguntaMapper.toEntity(perguntaRequestDto, anotacao));

        return perguntaMapper.toDto(pergunta,anotacao);
    }

    public PerguntasResponseDto gerarPerguntas(GerarPerguntasRequestDto pedido){
       Anotacao anotacao = anotacaoRepository.findById(pedido.getAnotacaoId())
               .orElseThrow(() -> new RecursoNaoEncontradoException("Anotação não encontrada."));

        PerguntasGeradasDto perguntasGeradas = perguntaIaService.gerarPergunta(anotacao,pedido);

        List<Pergunta> perguntas = perguntasGeradas.getPerguntas() == null
                ? List.of()
                : perguntasGeradas.getPerguntas().stream()
                .map(pergunta -> perguntaMapper.toEntityGerada(
                        pergunta,
                        anotacao,
                        pedido.getNivel(),
                        pedido.getTipo()
                ))
                .toList();

        if(perguntas.isEmpty()){
            throw new FalhaGeracaoPerguntasException("A IA não conseguiu gerar perguntas. Tente novamente.");
        }

        List<Pergunta> salvas = perguntaRepository.saveAll(perguntas);

        List<PerguntaResponseDto> respostas = salvas.stream()
                .map(pergunta -> perguntaMapper.toDto(pergunta,anotacao))
                .toList();

        return PerguntasResponseDto.builder()
                .perguntas(respostas)
                .build();
    }

}
