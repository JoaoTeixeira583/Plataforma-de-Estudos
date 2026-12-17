package com.estudos.PlataformaEstudos.service.usuario;

import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioRequestDto;
import com.estudos.PlataformaEstudos.dto.usuario.UsuarioResponseDto;
import com.estudos.PlataformaEstudos.exception.RegraNegocioException;
import com.estudos.PlataformaEstudos.mapper.usuario.UsuarioMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    public UsuarioResponseDto salvar(UsuarioRequestDto usuarioRequestDto){
        // para pradonizar o email
        String emailNormalizado = usuarioRequestDto.getEmail()
                // remove os espaços do começo e fim
                .strip()
                // transforma as letras em minúsculas
                .toLowerCase(Locale.ROOT);

        usuarioRequestDto.setEmail(emailNormalizado);

        if(usuarioRepository.existsByEmail(emailNormalizado)){
             throw new RegraNegocioException("Email ja existente");
         }

        Usuario usuario = usuarioRepository.save(usuarioMapper.toEntity(usuarioRequestDto));
        return usuarioMapper.toDto(usuario);
    }
}
