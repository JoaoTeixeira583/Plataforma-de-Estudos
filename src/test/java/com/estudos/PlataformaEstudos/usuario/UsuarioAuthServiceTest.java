package com.estudos.PlataformaEstudos.usuario;

import com.estudos.PlataformaEstudos.config.TokenProvider;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.auth.LoginRequestDto;
import com.estudos.PlataformaEstudos.dto.auth.LoginResponseDto;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioRequestDto;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioResponseDto;
import com.estudos.PlataformaEstudos.exception.comum.RegraNegocioException;
import com.estudos.PlataformaEstudos.mapper.usuario.UsuarioMapper;
import com.estudos.PlataformaEstudos.service.auth.AuthService;
import com.estudos.PlataformaEstudos.service.usuario.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioAuthServiceTest {

    @InjectMocks
    private UsuarioService usuarioService;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private UsuarioMapper usuarioMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private TokenProvider tokenProvider;

    @Test
    void salvarUsuarioComEmailNovo() {
        UsuarioRequestDto pedido = UsuarioRequestDto.builder()
                .nome("João")
                .email("  JOAO@EMAIL.COM  ")
                .senha("12345678")
                .build();
        Usuario usuario = new Usuario();
        Usuario usuarioSalvo = new Usuario();
        UsuarioResponseDto resposta = UsuarioResponseDto.builder()
                .id(1L)
                .nome("João")
                .email("joao@email.com")
                .build();

        when(usuarioRepository.existsByEmail("joao@email.com")).thenReturn(false);
        when(usuarioMapper.toEntity(pedido)).thenReturn(usuario);
        when(passwordEncoder.encode("12345678")).thenReturn("senha-criptografada");
        when(usuarioRepository.save(usuario)).thenReturn(usuarioSalvo);
        when(usuarioMapper.toDto(usuarioSalvo)).thenReturn(resposta);

        UsuarioResponseDto resultado = usuarioService.salvar(pedido);

        assertEquals("joao@email.com", usuario.getEmail());
        assertEquals("senha-criptografada", usuario.getSenha());
        assertEquals(resposta, resultado);
    }

    @Test
    void salvarUsuarioComEmailDuplicado() {
        UsuarioRequestDto pedido = UsuarioRequestDto.builder()
                .nome("João")
                .email("joao@email.com")
                .senha("12345678")
                .build();
        when(usuarioRepository.existsByEmail("joao@email.com")).thenReturn(true);

        assertThrows(RegraNegocioException.class,
                () -> usuarioService.salvar(pedido));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void loginNormalizaEmailEGeraToken() {
        AuthService authService = new AuthService(authenticationManager, tokenProvider);
        LoginRequestDto pedido = LoginRequestDto.builder()
                .email("  JOAO@EMAIL.COM ")
                .senha("12345678")
                .build();
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(tokenProvider.generarToken(authentication)).thenReturn("token-jwt");

        LoginResponseDto resultado = authService.login(pedido);

        assertEquals("token-jwt", resultado.getToken());
        verify(authenticationManager).authenticate(
                argThat(token -> token.getPrincipal().equals("joao@email.com")));
    }
}
