package com.estudos.PlataformaEstudos.mapper.materia;

import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.dto.materia.MateriaRequestDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaResponseDto;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioRequestDto;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioResponseDto;
import org.springframework.stereotype.Component;

@Component
public class MateriaMapper {

    public MateriaResponseDto toDto(Materia materia){
        return MateriaResponseDto.builder()
                .id(materia.getId())
                .nome(materia.getNome())
                .usuarioId(materia.getUsuario().getId())
                .categoriaId(materia.getCategoria() != null ? materia.getCategoria().getId() : null)
                .build();
    }

    public Materia toEntity(MateriaRequestDto materiaRequestDto,Usuario usuario){
        Materia materia = new Materia();

        materia.setNome(materiaRequestDto.getNome());
        materia.setUsuario(usuario);

        return materia;
    }
}
