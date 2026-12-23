package com.estudos.PlataformaEstudos.controller.pergunta;

import com.estudos.PlataformaEstudos.dto.pergunta.*;
import com.estudos.PlataformaEstudos.service.pergunta.PerguntaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/perguntas")
@RequiredArgsConstructor
public class PerguntaController {

    private final PerguntaService perguntaService;

    @PostMapping
    public ResponseEntity<PerguntaResponseDto> cadastrar(@RequestBody @Valid PerguntaRequestDto perguntaRequestDto, @AuthenticationPrincipal UserDetails userDetails){
        PerguntaResponseDto pergunta = perguntaService.salvar(perguntaRequestDto, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(pergunta);
    }

    @PostMapping("/gerar")
    public ResponseEntity<PerguntasResponseDto> gerarPerguntas(@RequestBody @Valid GerarPerguntasRequestDto pedido,@AuthenticationPrincipal UserDetails userDetails){
        PerguntasResponseDto perguntas = perguntaService.gerarPerguntas(pedido, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(perguntas);
    }

    @GetMapping("/materias/{materiaId}")
    public ResponseEntity<List<PerguntaResponseDto>> listarPorMateria(@PathVariable Long materiaId,@AuthenticationPrincipal UserDetails userDetails){
        List<PerguntaResponseDto> perguntas = perguntaService.listarPorMateria(materiaId, userDetails.getUsername());

        return ResponseEntity.ok(perguntas);
    }

    @DeleteMapping("/{perguntaId}")
    public ResponseEntity<Void> deletar(@PathVariable Long perguntaId,@AuthenticationPrincipal UserDetails userDetails) {
        perguntaService.deletarPergunta(perguntaId, userDetails.getUsername());

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{perguntaId}")
    public ResponseEntity<PerguntaResponseDto> atualizar(@PathVariable Long perguntaId, @RequestBody @Valid AtualizarPerguntaRequestDto atualizarPerguntaRequestDto, @AuthenticationPrincipal UserDetails userDetails) {
        PerguntaResponseDto perguntaAtualizada = perguntaService.atualizarPergunta(perguntaId, atualizarPerguntaRequestDto, userDetails.getUsername());

        return ResponseEntity.ok(perguntaAtualizada);
    }
}
