package com.estudos.PlataformaEstudos.service.pergunta;


import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.pergunta.PerguntaRepository;
import com.estudos.PlataformaEstudos.database.repository.respostas.RespostaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.pergunta.*;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.exception.pergunta.FalhaGeracaoPerguntasException;
import com.estudos.PlataformaEstudos.exception.pergunta.PerguntaEmUsoException;
import com.estudos.PlataformaEstudos.mapper.pergunta.PerguntaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PerguntaService {

    private final PerguntaRepository perguntaRepository;
    private final AnotacaoRepository anotacaoRepository;
    private final PerguntaMapper perguntaMapper;
    private final PerguntaIaService perguntaIaService;
    private final UsuarioRepository usuarioRepository;
    private final RespostaRepository respostaRepository;

    public PerguntaResponseDto salvar(PerguntaRequestDto perguntaRequestDto,String email){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Anotacao anotacao = anotacaoRepository.findById(perguntaRequestDto.getAnotacaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Anotação não encontrada."));

        if(!anotacao.getMateria().getUsuario().getId().equals(usuario.getId())){
            throw new RecursoNaoEncontradoException("Anotação não encontrada.");
        }

        Pergunta pergunta = perguntaRepository.save(perguntaMapper.toEntity(perguntaRequestDto, anotacao));

        return perguntaMapper.toDto(pergunta,anotacao);
    }

    public PerguntasResponseDto gerarPerguntas(GerarPerguntasRequestDto pedido,String email){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Anotacao anotacao = anotacaoRepository.findById(pedido.getAnotacaoId())
               .orElseThrow(() -> new RecursoNaoEncontradoException("Anotação não encontrada."));

        if(!anotacao.getMateria().getUsuario().getId().equals(usuario.getId())){
            throw new RecursoNaoEncontradoException("Anotação não encontrada.");
        }

        PerguntasGeradasDto perguntasGeradas = perguntaIaService.gerarPergunta(anotacao,pedido);

        if(perguntasGeradas == null){
            throw new FalhaGeracaoPerguntasException("A IA não conseguiu gerar perguntas. Tente novamente.");
        }

        List<Pergunta> perguntas = perguntasGeradas.getPerguntas() == null
                ? List.of()
                : perguntasGeradas.getPerguntas().stream()
                .map(pergunta -> perguntaMapper.toEntityGerada(
                        pergunta,
                        anotacao,
                        pedido.getNivel(),
                        pedido.getTipo()
                ))
                .toList();

        if(perguntas.isEmpty()){
            throw new FalhaGeracaoPerguntasException("A IA não conseguiu gerar perguntas. Tente novamente.");
        }

        List<Pergunta> salvas = perguntaRepository.saveAll(perguntas);

        List<PerguntaResponseDto> respostas = salvas.stream()
                .map(pergunta -> perguntaMapper.toDto(pergunta,anotacao))
                .toList();

        return PerguntasResponseDto.builder()
                .perguntas(respostas)
                .build();
    }

    public List<PerguntaResponseDto> listarPorMateria(Long materiaId,String email){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        List<Pergunta> perguntas = perguntaRepository.findByAnotacao_Materia_IdAndAnotacao_Materia_Usuario_Id(materiaId,usuario.getId());

        List<PerguntaResponseDto> perguntasDto = perguntas.stream()
                .map(pergunta -> perguntaMapper.toDto(pergunta,pergunta.getAnotacao()))
                .toList();

        return perguntasDto;
    }

    @Transactional
    public void deletarPergunta(Long perguntaId,String email){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Pergunta pergunta = perguntaRepository.findByIdAndAnotacaoMateriaUsuarioId(perguntaId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pergunta não encontrada."));

        if(respostaRepository.existsByPerguntaId(perguntaId)){
            throw new PerguntaEmUsoException("Não é possível excluir uma pergunta que possui respostas.");
        }
        perguntaRepository.delete(pergunta);
    }

    @Transactional
    public PerguntaResponseDto atualizarPergunta(Long perguntaId, AtualizarPerguntaRequestDto atualizarPerguntaRequestDto, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Pergunta pergunta = perguntaRepository.findByIdAndAnotacaoMateriaUsuarioId(perguntaId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pergunta não encontrada."));

        if(respostaRepository.existsByPerguntaId(perguntaId)){
            throw new PerguntaEmUsoException("Não é possível atualizar uma pergunta que possui respostas.");
        }
        pergunta.setEnunciado(atualizarPerguntaRequestDto.getEnunciado());
        pergunta.setNivel(atualizarPerguntaRequestDto.getNivel());
        pergunta.setTipo(atualizarPerguntaRequestDto.getTipo());
        pergunta.setRespostaEsperada(atualizarPerguntaRequestDto.getRespostaEsperada());

        Pergunta perguntaSalva = perguntaRepository.save(pergunta);

        return perguntaMapper.toDto(perguntaSalva, perguntaSalva.getAnotacao());
    }
}
