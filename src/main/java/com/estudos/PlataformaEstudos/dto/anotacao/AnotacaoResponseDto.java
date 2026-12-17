package com.estudos.PlataformaEstudos.dto.anotacao;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AnotacaoResponseDto {

    private Long id;
    private String titulo;
    private String conteudo;
    private Long materiaId;
}
