package com.estudos.PlataformaEstudos.dto.usuario;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioResponseDto {

    private Long id;
    private String nome;
    private String email;
}
