package com.estudos.PlataformaEstudos.dto.conversa;

import com.estudos.PlataformaEstudos.enums.conversa.PapelMensagem;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HistoricoMensagemResponseDto {

    private Long id;
    private String conteudo;
    private PapelMensagem papel;
    private LocalDateTime criadaEm;
}
