package com.estudos.PlataformaEstudos.controller.resposta;

import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.dto.resposta.RespostaRequestDto;
import com.estudos.PlataformaEstudos.dto.resposta.RespostaResponseDto;
import com.estudos.PlataformaEstudos.service.resposta.RespostaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<RespostaResponseDto> salvar(@RequestBody @Valid RespostaRequestDto pedido, Usuario usuario){
        RespostaResponseDto resposta = respostaService.responder(pedido,usuario);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }
}
