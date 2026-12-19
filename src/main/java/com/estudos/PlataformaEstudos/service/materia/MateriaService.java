package com.estudos.PlataformaEstudos.service.materia;

import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.materia.MateriaRequestDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaResponseDto;
import com.estudos.PlataformaEstudos.exception.MateriaJaCadastradaException;
import com.estudos.PlataformaEstudos.exception.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.materia.MateriaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MateriaService {

    private final MateriaRepository materiaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MateriaMapper materiaMapper;

    public MateriaResponseDto salvar(MateriaRequestDto materiaRequestDto,String email) {

        String nomeNormalizado = materiaRequestDto.getNome()
                .strip()
                .toLowerCase(Locale.ROOT);

        materiaRequestDto.setNome(nomeNormalizado);

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        if(materiaRepository.existsByUsuarioIdAndNomeIgnoreCase(usuario.getId(),nomeNormalizado)){
            throw new MateriaJaCadastradaException("Este usuário já possui uma matéria com esse nome.");
        }

        Materia materia = materiaRepository.save(materiaMapper.toEntity(materiaRequestDto,usuario));
        return materiaMapper.toDto(materia);
    }

    public List<MateriaResponseDto> listarMinhasMaterias(String email){
         Usuario usuario = usuarioRepository.findByEmail(email)
                 .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

         List<Materia> materias = materiaRepository.findByUsuarioId(usuario.getId());

         List<MateriaResponseDto> materiasDto = materias.stream()
                 .map(materia -> materiaMapper.toDto(materia))
                 .toList();

         return materiasDto;
    }
}
