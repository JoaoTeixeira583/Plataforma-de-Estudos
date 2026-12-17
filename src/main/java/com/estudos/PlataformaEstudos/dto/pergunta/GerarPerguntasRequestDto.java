package com.estudos.PlataformaEstudos.dto.pergunta;

import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaNivel;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaTipo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GerarPerguntasRequestDto {

    @NotNull
    @Positive
    private Long anotacaoId;

    @NotNull
    private PerguntaNivel nivel;

    @NotNull
    private PerguntaTipo tipo;

    @NotNull
    @Positive
    @Max(10)
    private Integer quantidade;
}
