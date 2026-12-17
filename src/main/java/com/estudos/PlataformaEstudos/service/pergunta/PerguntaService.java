package com.estudos.PlataformaEstudos.service.pergunta;


import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.pergunta.PerguntaRepository;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaResponseDto;
import com.estudos.PlataformaEstudos.exception.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.pergunta.PerguntaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PerguntaService {

    private final PerguntaRepository perguntaRepository;
    private final AnotacaoRepository anotacaoRepository;
    private final PerguntaMapper perguntaMapper;

    public PerguntaResponseDto salvar(PerguntaRequestDto perguntaRequestDto){
        Anotacao anotacao = anotacaoRepository.findById(perguntaRequestDto.getAnotacaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Anotação não encontrada."));

        Pergunta pergunta = perguntaRepository.save(perguntaMapper.toEntity(perguntaRequestDto, anotacao));

        return perguntaMapper.toDto(pergunta,anotacao);
    }

}
