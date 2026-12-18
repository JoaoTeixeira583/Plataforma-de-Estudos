package com.estudos.PlataformaEstudos.dto.resposta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RespostaRequestDto {

    @NotBlank
    private String conteudo;

    @Positive
    @NotNull
    private Long perguntaId;
}
