package com.estudos.PlataformaEstudos.dto.pergunta;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
// representa a reposta completa da IA
public class PerguntasGeradasDto {

    private List<PerguntaGeradaDto> perguntas;

}
