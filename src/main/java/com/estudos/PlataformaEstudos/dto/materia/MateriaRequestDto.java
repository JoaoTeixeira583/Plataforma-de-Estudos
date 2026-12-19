package com.estudos.PlataformaEstudos.dto.materia;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MateriaRequestDto {

    @NotBlank(message = "O nome da matéria é obrigatório.")
    private String nome;
}
