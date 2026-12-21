package com.estudos.PlataformaEstudos.dto.materia;

import jakarta.validation.constraints.NotBlank;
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

    @Positive(message = "O ID da categoria deve ser maior que zero.")
    private Long categoriaId;
}
