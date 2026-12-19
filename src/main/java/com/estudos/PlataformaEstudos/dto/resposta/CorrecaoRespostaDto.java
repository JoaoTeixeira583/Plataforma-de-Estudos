package com.estudos.PlataformaEstudos.dto.resposta;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CorrecaoRespostaDto {

    private Integer nota;
    private String feedback;

}
