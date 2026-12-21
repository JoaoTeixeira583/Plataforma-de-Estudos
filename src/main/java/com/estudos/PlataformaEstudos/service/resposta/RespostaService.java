package com.estudos.PlataformaEstudos.service.resposta;


import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.database.model.resposta.Resposta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.pergunta.PerguntaRepository;
import com.estudos.PlataformaEstudos.database.repository.respostas.RespostaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.resposta.CorrecaoRespostaDto;
import com.estudos.PlataformaEstudos.dto.resposta.RespostaRequestDto;
import com.estudos.PlataformaEstudos.dto.resposta.RespostaResponseDto;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.respostas.RespostaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RespostaService {

    private final RespostaRepository respostaRepository;
    private final PerguntaRepository perguntaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CorrecaoRespostaIaService correcaoRespostaIaService;
    private final RespostaMapper respostaMapper;

    public RespostaResponseDto responder(RespostaRequestDto pedido,
                                         String email
                                         ){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(()-> new RecursoNaoEncontradoException("Usuário não encontrado"));

        // buscar pergunta
        Pergunta pergunta = perguntaRepository.findById(pedido.getPerguntaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pergunta não encontrada"));

        if(!pergunta.getAnotacao().getMateria().getUsuario().getId().equals(usuario.getId())){
             throw new RecursoNaoEncontradoException("Pergunta não encontrada");
        }

        CorrecaoRespostaDto correcao = correcaoRespostaIaService.corrigirResposta(pergunta.getEnunciado(),pergunta.getRespostaEsperada(),pedido.getConteudo());

        Resposta resposta = respostaMapper.toEntity(pedido,pergunta,usuario);

        resposta.setNota(correcao.getNota());
        resposta.setFeedbackIa(correcao.getFeedback());
        resposta.setRespondidaEm(LocalDateTime.now());

        Resposta salva = respostaRepository.save(resposta);

        return respostaMapper.toDto(salva);
    }
}
