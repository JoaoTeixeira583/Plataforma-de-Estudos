package com.estudos.PlataformaEstudos.service.usuario;

import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioRequestDto;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioResponseDto;
import com.estudos.PlataformaEstudos.enums.perfil.Perfil;
import com.estudos.PlataformaEstudos.exception.comum.RegraNegocioException;
import com.estudos.PlataformaEstudos.mapper.usuario.UsuarioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponseDto salvar(UsuarioRequestDto usuarioRequestDto){
        // para pradonizar o email
        String emailNormalizado = usuarioRequestDto.getEmail()
                // remove os espaços do começo e fim
                .strip()
                // transforma as letras em minúsculas
                .toLowerCase(Locale.ROOT);

        if(usuarioRepository.existsByEmail(emailNormalizado)){
            throw new RegraNegocioException("Email ja existente");
        }

        Usuario usuario = usuarioMapper.toEntity(usuarioRequestDto);
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(usuarioRequestDto.getSenha()));
        usuario.setPerfil(Perfil.USUARIO);

        Usuario salvo = usuarioRepository.save(usuario);
        return usuarioMapper.toDto(salvo);
    }
}
