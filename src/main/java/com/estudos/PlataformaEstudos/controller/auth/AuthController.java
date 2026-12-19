package com.estudos.PlataformaEstudos.controller.auth;

import com.estudos.PlataformaEstudos.dto.auth.LoginRequestDto;
import com.estudos.PlataformaEstudos.dto.auth.LoginResponseDto;
import com.estudos.PlataformaEstudos.service.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid LoginRequestDto loginRequestDto){
        LoginResponseDto login = authService.login(loginRequestDto);

        return ResponseEntity.ok(login);
    }
}
