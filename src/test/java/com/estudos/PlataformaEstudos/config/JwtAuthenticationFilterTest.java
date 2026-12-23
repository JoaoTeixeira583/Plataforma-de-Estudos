package com.estudos.PlataformaEstudos.config;

import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.enums.perfil.Perfil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
public class JwtAuthenticationFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private TokenProvider tokenProvider;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void acessarComTokenInvalidoDeveRetornar401()throws Exception{
        mockMvc.perform(get("/categorias")
                .header("Authorization", "Bearer tokenInvalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void acessarComTokenExpiradoDeveRetornar401() throws Exception {
        SecretKey chave = Keys.hmacShaKeyFor(
                jwtSecret.getBytes(StandardCharsets.UTF_8)
        );

        Instant agora = Instant.now();

        String token = Jwts.builder()
                .subject("teste@email.com")
                .issuedAt(Date.from(agora.minusSeconds(7200)))
                .expiration(Date.from(agora.minusSeconds(3600)))
                .signWith(chave)
                .compact();

        mockMvc.perform(get("/categorias")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    public void acessarComTokenValidoDeveRetornar200() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuário de teste");
        usuario.setEmail("teste-" + UUID.randomUUID() + "@email.com");
        usuario.setPerfil(Perfil.USUARIO);
        usuario.setSenha(passwordEncoder.encode("123456"));

        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        String token = tokenProvider.montarToken(usuarioSalvo.getEmail());

        mockMvc.perform(get("/categorias")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
