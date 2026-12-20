package com.estudos.PlataformaEstudos.dto.conversa;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ConversaResponseDto {

    private Long id;
    private String titulo;
    private LocalDateTime criadaEm;
    private LocalDateTime atualizadaEm;

}
