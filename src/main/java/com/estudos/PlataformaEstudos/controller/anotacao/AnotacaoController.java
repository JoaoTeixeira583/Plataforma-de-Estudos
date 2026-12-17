package com.estudos.PlataformaEstudos.controller.anotacao;

import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoRequestDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoResponseDto;
import com.estudos.PlataformaEstudos.service.anotacao.AnotacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/anotacoes")
@RequiredArgsConstructor
public class AnotacaoController {

    private final AnotacaoService anotacaoService;

    @PostMapping
    public ResponseEntity<AnotacaoResponseDto> cadastrar(@RequestBody @Valid AnotacaoRequestDto anotacaoRequestDto){
        AnotacaoResponseDto anotacao = anotacaoService.salvar(anotacaoRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(anotacao);
    }
}
