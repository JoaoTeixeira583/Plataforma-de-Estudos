package com.estudos.PlataformaEstudos.dto.categoria;

import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlterarCategoriaRequestDto {

    @Positive(message = "O ID da categoria deve ser maior que zero.")
    private Long categoriaId;
}
