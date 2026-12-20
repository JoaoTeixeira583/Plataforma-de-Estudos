package com.estudos.PlataformaEstudos.dto.conversa;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MensagemChatRequestDto {

    @NotBlank(message = "A mensagem não pode ficar vazia.")
    private String conteudo;
}
