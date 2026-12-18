package com.estudos.PlataformaEstudos.controller.pergunta;

import com.estudos.PlataformaEstudos.dto.pergunta.GerarPerguntasRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaResponseDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntasResponseDto;
import com.estudos.PlataformaEstudos.service.pergunta.PerguntaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/perguntas")
@RequiredArgsConstructor
public class PerguntaController {

    private final PerguntaService perguntaService;

    @PostMapping
    public ResponseEntity<PerguntaResponseDto> cadastrar(@RequestBody @Valid PerguntaRequestDto perguntaRequestDto){
        PerguntaResponseDto pergunta = perguntaService.salvar(perguntaRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(pergunta);
    }

    @PostMapping("/gerar")
    public ResponseEntity<PerguntasResponseDto> gerarPerguntas(@RequestBody @Valid GerarPerguntasRequestDto pedido){
        PerguntasResponseDto perguntas = perguntaService.gerarPerguntas(pedido);

        return ResponseEntity.status(HttpStatus.CREATED).body(perguntas);
    }
}
