package com.estudos.PlataformaEstudos.dto.pergunta;

import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaNivel;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaTipo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PerguntaRequestDto {

    @NotBlank(message = "O enunciado da pergunta é obrigatório.")
    private String enunciado;

    @NotNull(message = "O nível da pergunta é obrigatório.")
    private PerguntaNivel nivel;

    @NotNull(message = "O tipo da pergunta é obrigatório.")
    private PerguntaTipo tipo;

    @NotBlank(message = "A resposta esperada é obrigatória.")
    private String respostaEsperada;

    @NotNull(message = "O ID da anotação é obrigatório.")
    private Long anotacaoId;
}
