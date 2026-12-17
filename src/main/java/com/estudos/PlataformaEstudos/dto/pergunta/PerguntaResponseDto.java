package com.estudos.PlataformaEstudos.dto.pergunta;

import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaNivel;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaTipo;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PerguntaResponseDto {

    private Long id;
    private String enunciado;
    private PerguntaNivel nivel;
    private PerguntaTipo tipo;
    private String respostaEsperada;
    private Long anotacaoId;
}
