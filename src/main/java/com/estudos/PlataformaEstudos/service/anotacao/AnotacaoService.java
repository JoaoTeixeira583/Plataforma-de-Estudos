package com.estudos.PlataformaEstudos.service.anotacao;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoRequestDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoResponseDto;
import com.estudos.PlataformaEstudos.exception.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.anotacao.AnotacaoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnotacaoService {

    private final AnotacaoRepository anotacaoRepository;
    private final MateriaRepository materiaRepository;
    private final AnotacaoMapper anotacaoMapper;

    public AnotacaoResponseDto salvar(AnotacaoRequestDto anotacaoRequestDto){
        Materia materia = materiaRepository.findById(anotacaoRequestDto.getMateriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada."));

        Anotacao anotacao = anotacaoRepository.save(anotacaoMapper.toEntity(anotacaoRequestDto,materia));

        return anotacaoMapper.toDto(anotacao);
    }
}
