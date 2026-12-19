package com.estudos.PlataformaEstudos.controller.resposta;

import com.estudos.PlataformaEstudos.dto.resposta.RespostaRequestDto;
import com.estudos.PlataformaEstudos.dto.resposta.RespostaResponseDto;
import com.estudos.PlataformaEstudos.service.resposta.RespostaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/respostas")
@RequiredArgsConstructor
public class RespostaController {

    private final RespostaService respostaService;

    @PostMapping
    public ResponseEntity<RespostaResponseDto> salvar(@RequestBody @Valid RespostaRequestDto pedido, @AuthenticationPrincipal UserDetails userDetails){
        RespostaResponseDto resposta = respostaService.responder(pedido, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
}
