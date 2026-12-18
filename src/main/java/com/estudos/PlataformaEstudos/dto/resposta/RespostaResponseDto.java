package com.estudos.PlataformaEstudos.dto.resposta;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RespostaResponseDto {

    private Long id;
    private String conteudo;
    private Integer nota;
    private String feedbackIa;
    private LocalDateTime respondidaEm;
    private LocalDateTime revisarEm;
    private Long perguntaId;

}
