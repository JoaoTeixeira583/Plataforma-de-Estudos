package com.estudos.PlataformaEstudos.dto.anotacao;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AtualizarAnotacaoRequestDto {

    @NotBlank(message = "O título da anotação é obrigatório.")
    private String titulo;

    @NotBlank(message = "O conteúdo da anotação é obrigatório.")
    private String conteudo;
}
