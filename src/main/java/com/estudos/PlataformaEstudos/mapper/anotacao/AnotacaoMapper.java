package com.estudos.PlataformaEstudos.mapper.anotacao;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoRequestDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoResponseDto;
import org.springframework.stereotype.Component;

@Component
public class AnotacaoMapper {

    public AnotacaoResponseDto toDto(Anotacao anotacao){
        return AnotacaoResponseDto.builder()
                .id(anotacao.getId())
                .titulo(anotacao.getTitulo())
                .conteudo(anotacao.getConteudo())
                .materiaId(anotacao.getMateria().getId())
                .build();
    }

    public Anotacao toEntity(AnotacaoRequestDto anotacaoRequestDto,Materia materia){
        Anotacao anotacao = new Anotacao();

        anotacao.setTitulo(anotacaoRequestDto.getTitulo());
        anotacao.setConteudo(anotacaoRequestDto.getConteudo());
        anotacao.setMateria(materia);

        return anotacao;
    }
}
