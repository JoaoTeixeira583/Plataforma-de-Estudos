package com.estudos.PlataformaEstudos.controller.anotacao;

import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoRequestDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoResponseDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AtualizarAnotacaoRequestDto;
import com.estudos.PlataformaEstudos.service.anotacao.AnotacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/anotacoes")
@RequiredArgsConstructor
public class AnotacaoController {

    private final AnotacaoService anotacaoService;

    @PostMapping
    public ResponseEntity<AnotacaoResponseDto> cadastrar(@RequestBody @Valid AnotacaoRequestDto anotacaoRequestDto,@AuthenticationPrincipal UserDetails userDetails){
        AnotacaoResponseDto anotacao = anotacaoService.salvar(anotacaoRequestDto, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(anotacao);
    }

    @GetMapping("/materia/{materiaId}")
    public ResponseEntity<List<AnotacaoResponseDto>> listarPorMateria(@PathVariable Long materiaId, @AuthenticationPrincipal UserDetails userDetails){
        List<AnotacaoResponseDto> anotacoes = anotacaoService.listarPorMateria(materiaId, userDetails.getUsername());

        return ResponseEntity.ok(anotacoes);
    }

    @PutMapping("/{anotacaoId}")
    public ResponseEntity<AnotacaoResponseDto> atualizar(@PathVariable Long anotacaoId, @RequestBody @Valid AtualizarAnotacaoRequestDto atualizarAnotacaoRequestDto, @AuthenticationPrincipal UserDetails userDetails) {
        AnotacaoResponseDto anotacaoAtualizada = anotacaoService.atualizarAnotacao(anotacaoId, atualizarAnotacaoRequestDto, userDetails.getUsername());

        return ResponseEntity.ok(anotacaoAtualizada);
    }

    @DeleteMapping("/{anotacaoId}")
    public ResponseEntity<Void> deletar(@PathVariable Long anotacaoId, @AuthenticationPrincipal UserDetails userDetails) {
        anotacaoService.deletarAnotacao(anotacaoId, userDetails.getUsername());

        return ResponseEntity.noContent().build();
    }

}
