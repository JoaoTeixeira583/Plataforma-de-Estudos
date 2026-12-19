package com.estudos.PlataformaEstudos.service.auth;

import com.estudos.PlataformaEstudos.config.TokenProvider;
import com.estudos.PlataformaEstudos.dto.auth.LoginRequestDto;
import com.estudos.PlataformaEstudos.dto.auth.LoginResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final TokenProvider tokenProvider;

    public LoginResponseDto login(LoginRequestDto loginRequestDto){
        String emailNormalizado = loginRequestDto.getEmail()
                .strip()
                .toLowerCase(Locale.ROOT);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(emailNormalizado, loginRequestDto.getSenha())
        );

        String token = tokenProvider.generarToken(authentication);

        return LoginResponseDto.builder()
                .token(token)
                .build();
    }
}
