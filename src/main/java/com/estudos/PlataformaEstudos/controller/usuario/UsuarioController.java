package com.estudos.PlataformaEstudos.controller.usuario;

import com.estudos.PlataformaEstudos.dto.usuario.UsuarioRequestDto;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioResponseDto;
import com.estudos.PlataformaEstudos.service.usuario.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<UsuarioResponseDto> cadastrar(@RequestBody @Valid UsuarioRequestDto usuarioRequestDto){
        UsuarioResponseDto usuarioCadastrado = usuarioService.salvar(usuarioRequestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCadastrado);
    }
}
