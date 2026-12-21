package com.estudos.PlataformaEstudos.dto.materia;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MateriaResponseDto {

    private long id;
    private String nome;
    private Long usuarioId;
    private Long categoriaId;
}
