package com.estudos.PlataformaEstudos.service.materia;

import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.model.resposta.Resposta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.database.repository.respostas.RespostaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.materia.DesempenhoMateriaResponseDto;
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
    private final RespostaRepository respostaRepository;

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

    public DesempenhoMateriaResponseDto consultarDesempenho(Long materiaId,String email){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Usuário não encontrado."));

        if(!materiaRepository.existsByIdAndUsuarioId(materiaId, usuario.getId())){
             throw new RecursoNaoEncontradoException("Matéria não encontrada.");
        }

        List<Resposta> respostas = respostaRepository.findByPergunta_Anotacao_Materia_IdAndPergunta_Anotacao_Materia_Usuario_Id(materiaId,usuario.getId());

        // filtar as repostas com mais ou igual de 70
        // e contar quants passaram para esse filtro
        int acertos = (int) respostas.stream()
                .filter(reposta -> reposta.getNota() >= 70)
                .count();

        var totalRespostas = respostas.size();
        var erros = totalRespostas - acertos;
        var mediaNotas = respostas.stream()
                // pega a nota de cada resposta e cria um fluxo de numeros inteiros
                .mapToInt(Resposta::getNota)
                // calcula a média desses números
                .average()
                // quando não ha nota para calcular deixa 0.0
                .orElse(0.0);

        return DesempenhoMateriaResponseDto.builder()
                .materiaId(materiaId)
                .totalRespostas(totalRespostas)
                .acertos(acertos)
                .erros(erros)
                .mediaNotas(mediaNotas)
                .build();
    }
}
