package com.estudos.PlataformaEstudos.service.materia;

import com.estudos.PlataformaEstudos.database.model.categoria.Categoria;
import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.model.resposta.Resposta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.categoria.CategoriaRepository;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.database.repository.respostas.RespostaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.categoria.AlterarCategoriaRequestDto;
import com.estudos.PlataformaEstudos.dto.materia.DesempenhoMateriaResponseDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaRequestDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaResponseDto;
import com.estudos.PlataformaEstudos.dto.materia.RenomearMateriaRequestDto;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.exception.materia.MateriaEmUsoException;
import com.estudos.PlataformaEstudos.exception.materia.MateriaJaCadastradaException;
import com.estudos.PlataformaEstudos.mapper.materia.MateriaMapper;
import com.estudos.PlataformaEstudos.service.categoria.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MateriaService {

    private final MateriaRepository materiaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MateriaMapper materiaMapper;
    private final RespostaRepository respostaRepository;
    private final CategoriaRepository categoriaRepository;
    private final AnotacaoRepository anotacaoRepository;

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

        Categoria categoria = null;
        if(materiaRequestDto.getCategoriaId() != null){
            categoria = categoriaRepository.findById(materiaRequestDto.getCategoriaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
        }

        Materia materia = materiaMapper.toEntity(materiaRequestDto,usuario);
        materia.setCategoria(categoria);
        Materia materiaSalva = materiaRepository.save(materia);
        return materiaMapper.toDto(materiaSalva);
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

    public MateriaResponseDto alterarCategoria(Long materiaId, AlterarCategoriaRequestDto requestDto, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        Materia materia = materiaRepository.findByIdAndUsuarioId(materiaId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada."));

        Categoria categoria = null;
        if(requestDto.getCategoriaId() != null) {
            categoria = categoriaRepository.findById(requestDto.getCategoriaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
        }

        materia.setCategoria(categoria);
        Materia materiaAtualizada = materiaRepository.save(materia);
        return materiaMapper.toDto(materiaAtualizada);
    }

    public List<MateriaResponseDto> listarPorCategoria(Long categoriaId, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        if(!categoriaRepository.existsById(categoriaId)){
            throw new RecursoNaoEncontradoException("Categoria não encontrada.");
        }

        List<Materia> materias = materiaRepository.findByUsuarioIdAndCategoriaId(usuario.getId(), categoriaId);

        return materias.stream()
                .map(materia -> materiaMapper.toDto(materia))
                .toList();
    }

    public MateriaResponseDto renomearMateria(Long materiaId, RenomearMateriaRequestDto renomearMateriaRequestDto, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        Materia materia = materiaRepository.findByIdAndUsuarioId(materiaId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada."));

        String nomeNormalizado = renomearMateriaRequestDto.getNome().strip().toLowerCase(Locale.ROOT);

        if(!materia.getNome().equalsIgnoreCase(nomeNormalizado) && materiaRepository.existsByUsuarioIdAndNomeIgnoreCase(usuario.getId(), nomeNormalizado)) {
            throw new MateriaJaCadastradaException("Este usuário já possui uma matéria com esse nome.");
        }

        materia.setNome(nomeNormalizado);
        Materia materiaAtualizada = materiaRepository.save(materia);
        return materiaMapper.toDto(materiaAtualizada);
    }

    @Transactional
    public void deletarMateria(Long materiaId, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário autenticado não encontrado."));

        Materia materia = materiaRepository.findByIdAndUsuarioId(materiaId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada."));

        // Verifica se existem anotações vinculadas à matéria
        if (anotacaoRepository.existsByMateriaId(materiaId)) {
            throw new MateriaEmUsoException("Não é possível deletar a matéria, pois existem anotações vinculadas a ela.");
        }

        materiaRepository.delete(materia);
    }
}
