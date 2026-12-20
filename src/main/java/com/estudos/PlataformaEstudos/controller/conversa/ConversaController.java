package com.estudos.PlataformaEstudos.controller.conversa;

import com.estudos.PlataformaEstudos.dto.conversa.*;
import com.estudos.PlataformaEstudos.service.conversa.ConversaService;
import com.estudos.PlataformaEstudos.service.conversa.TutorChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/conversas")
@RequiredArgsConstructor
public class ConversaController {

    private final ConversaService conversaService;
    private final TutorChatService tutorChatService;

    @PostMapping("/{conversaId}/mensagens")
    public ResponseEntity<MensagemChatResponseDto> enviarMensagem(@PathVariable Long conversaId, @RequestBody @Valid MensagemChatRequestDto pedido, @AuthenticationPrincipal UserDetails userDetails){
         MensagemChatResponseDto envioMensagem = tutorChatService.enviarMensagem(conversaId,pedido, userDetails.getUsername());

         return ResponseEntity.ok(envioMensagem);
    }

    @PostMapping
    public ResponseEntity<ConversaResponseDto> criarConversa(@AuthenticationPrincipal UserDetails userDetails){
        ConversaResponseDto conversa = conversaService.criarConversa(userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(conversa);
    }

    @GetMapping("/{conversaId}/mensagens")
    public ResponseEntity<List<HistoricoMensagemResponseDto>> listarHistorico(@PathVariable Long conversaId, @AuthenticationPrincipal UserDetails userDetails){
        List<HistoricoMensagemResponseDto> historico = tutorChatService.listarHistorico(conversaId, userDetails.getUsername());

        return ResponseEntity.ok(historico);
    }

    @GetMapping
    public ResponseEntity<List<ConversaResponseDto>> listarMinhasConversas(@AuthenticationPrincipal UserDetails userDetails){
        List<ConversaResponseDto> conversas = conversaService.listarMinhasConversas(userDetails.getUsername());

        return ResponseEntity.ok(conversas);
    }

    @PatchMapping("/{conversaId}/titulo")
    public ResponseEntity<ConversaResponseDto> renomearConversa(@PathVariable Long conversaId, @RequestBody @Valid ConversaRequestDto pedido, @AuthenticationPrincipal UserDetails userDetails){
        ConversaResponseDto conversa = conversaService.renomearConversa(conversaId, pedido, userDetails.getUsername());

        return ResponseEntity.ok(conversa);
    }

    @DeleteMapping("/{conversaId}")
    public ResponseEntity<Void> excluirConversa(@PathVariable Long conversaId, @AuthenticationPrincipal UserDetails userDetails){
        conversaService.excluirConversa(conversaId, userDetails.getUsername());

        return ResponseEntity.noContent().build();
    }
}
