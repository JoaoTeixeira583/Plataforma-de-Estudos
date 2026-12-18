package com.estudos.PlataformaEstudos.dto.pergunta;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PerguntasResponseDto {

    private List<PerguntaResponseDto> perguntas;
}
