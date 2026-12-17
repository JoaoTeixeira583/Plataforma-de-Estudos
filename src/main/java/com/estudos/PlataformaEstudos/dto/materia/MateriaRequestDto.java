package com.estudos.PlataformaEstudos.dto.materia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MateriaRequestDto {

    @NotBlank(message = "O nome da matéria é obrigatório.")
    private String nome;

    @NotNull(message = "O ID do usuário é obrigatório.")
    @Positive
    private Long usuarioId;
}
