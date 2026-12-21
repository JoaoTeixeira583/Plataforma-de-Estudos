package com.estudos.PlataformaEstudos.mapper.categoria;

import com.estudos.PlataformaEstudos.database.model.categoria.Categoria;
import com.estudos.PlataformaEstudos.dto.categoria.CategoriaRequestDto;
import com.estudos.PlataformaEstudos.dto.categoria.CategoriaResponseDto;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public CategoriaResponseDto toDto(Categoria categoria){
        return CategoriaResponseDto.builder()
                .id(categoria.getId())
                .nome(categoria.getNome())
                .descricao(categoria.getDescricao())
                .build();

    }

    public Categoria toEntity(CategoriaRequestDto categoriaRequestDto){
        Categoria categoria = new Categoria();

        categoria.setNome(categoriaRequestDto.getNome());
        categoria.setDescricao(categoriaRequestDto.getDescricao());

        return categoria;
    }
}
