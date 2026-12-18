package com.estudos.PlataformaEstudos.dto.pergunta;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
// representa uma pergunta
public class PerguntaGeradaDto {

    private String enunciado;
    private String respostaEsperada;
}
