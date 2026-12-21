package com.estudos.PlataformaEstudos.dto.materia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RenomearMateriaRequestDto {

    @NotBlank(message = "O nome da matéria não pode ser nulo ou vazio.")
    @Size(max = 100,message = "O nome da matéria não pode ter mais de 100 caracteres.")
    private String nome;
}
