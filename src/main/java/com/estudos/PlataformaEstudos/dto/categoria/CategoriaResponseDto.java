package com.estudos.PlataformaEstudos.dto.categoria;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CategoriaResponseDto {

    private Long id;
    private String nome;
    private String descricao;
}
