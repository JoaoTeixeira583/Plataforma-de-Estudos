package com.estudos.PlataformaEstudos.dto.materia;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DesempenhoMateriaResponseDto {

    private Long materiaId;
    private Integer totalRespostas;
    private Integer acertos;
    private Integer erros;
    private Double mediaNotas;

}
