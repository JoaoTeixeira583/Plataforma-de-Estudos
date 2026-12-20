package com.estudos.PlataformaEstudos.dto.conversa;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MensagemChatResponseDto {

    private Long conversaId;
    private String resposta;
    private LocalDateTime criadaEm;

}
