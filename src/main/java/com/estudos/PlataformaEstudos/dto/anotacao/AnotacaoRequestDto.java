package com.estudos.PlataformaEstudos.dto.anotacao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AnotacaoRequestDto {

    @NotBlank(message = "O titulo da anotação é obrigatório.")
    private String titulo;

    @NotBlank(message = "O conteúdo da anotação é obrigatório.")
    private String conteudo;

    @NotNull(message = "O ID da matéria é obrigatório")
    @Positive(message = "O ID da matéria deve ser maior que zero")
    private Long materiaId;
}
