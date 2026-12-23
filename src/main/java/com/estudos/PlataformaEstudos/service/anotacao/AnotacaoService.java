package com.estudos.PlataformaEstudos.service.anotacao;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.database.repository.pergunta.PerguntaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoRequestDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoResponseDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AtualizarAnotacaoRequestDto;
import com.estudos.PlataformaEstudos.exception.anotacao.AnotacaoEmUsoException;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.anotacao.AnotacaoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnotacaoService {

    private final AnotacaoRepository anotacaoRepository;
    private final MateriaRepository materiaRepository;
    private final AnotacaoMapper anotacaoMapper;
    private final UsuarioRepository usuarioRepository;
    private final PerguntaRepository perguntaRepository;

    public AnotacaoResponseDto salvar(AnotacaoRequestDto anotacaoRequestDto,String email){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        Materia materia = materiaRepository.findByIdAndUsuarioId(anotacaoRequestDto.getMateriaId(), usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada."));

        Anotacao anotacao = anotacaoRepository.save(anotacaoMapper.toEntity(anotacaoRequestDto,materia));

        return anotacaoMapper.toDto(anotacao);
    }

    public List<AnotacaoResponseDto> listarPorMateria(Long materiaId, String email){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        Materia materia = materiaRepository.findByIdAndUsuarioId(materiaId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matéria não encontrada para o usuário."));

        List<Anotacao> anotacoes = anotacaoRepository.findByMateriaIdAndMateriaUsuarioId(materia.getId(), usuario.getId());

        List<AnotacaoResponseDto> anotacoesDto = anotacoes.stream()
                .map(anotacaoMapper::toDto)
                .toList();

        return anotacoesDto;
    }

    public AnotacaoResponseDto atualizarAnotacao(Long anotacaoId, AtualizarAnotacaoRequestDto atualizarAnotacaoRequestDto, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        Anotacao anotacao = anotacaoRepository.findByIdAndMateriaUsuarioId(anotacaoId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Anotação não encontrada."));


        anotacao.setTitulo(atualizarAnotacaoRequestDto.getTitulo());
        anotacao.setConteudo(atualizarAnotacaoRequestDto.getConteudo());

        Anotacao anotacaoAtualizada = anotacaoRepository.save(anotacao);

        return anotacaoMapper.toDto(anotacaoAtualizada);
    }

    @Transactional
    public void deletarAnotacao(Long anotacaoId, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        Anotacao anotacao = anotacaoRepository.findByIdAndMateriaUsuarioId(anotacaoId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Anotação não encontrada."));

        if(perguntaRepository.existsByAnotacaoId(anotacaoId)) {
            throw new AnotacaoEmUsoException("Não é possível deletar a anotação, pois existem perguntas associadas a ela.");

        }

        anotacaoRepository.delete(anotacao);
    }
}
