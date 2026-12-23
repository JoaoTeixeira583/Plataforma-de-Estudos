package com.estudos.PlataformaEstudos.resposta;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.materia.Materia;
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
import com.estudos.PlataformaEstudos.service.resposta.CorrecaoRespostaIaService;
import com.estudos.PlataformaEstudos.service.resposta.RespostaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RespostaServiceTest {

    @InjectMocks
    private RespostaService respostaService;
    @Mock
    private RespostaRepository respostaRepository;
    @Mock
    private PerguntaRepository perguntaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private CorrecaoRespostaIaService correcaoRespostaIaService;
    @Mock
    private RespostaMapper respostaMapper;

    @Test
    void responderPerguntaPropriaCorrigeNota() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Usuario proprietario = new Usuario();
        proprietario.setId(1L);
        Materia materia = new Materia();
        materia.setUsuario(proprietario);
        Anotacao anotacao = new Anotacao();
        anotacao.setMateria(materia);
        Pergunta pergunta = new Pergunta();
        pergunta.setId(2L);
        pergunta.setEnunciado("Quanto é 2 + 2?");
        pergunta.setRespostaEsperada("4");
        pergunta.setAnotacao(anotacao);
        RespostaRequestDto pedido = RespostaRequestDto.builder()
                .perguntaId(2L)
                .conteudo("Quatro")
                .build();
        CorrecaoRespostaDto correcao = CorrecaoRespostaDto.builder()
                .nota(90)
                .feedback("Correta")
                .build();
        Resposta resposta = new Resposta();
        Resposta salva = new Resposta();
        RespostaResponseDto respostaEsperada = RespostaResponseDto.builder()
                .id(3L)
                .nota(90)
                .build();

        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(perguntaRepository.findById(2L)).thenReturn(Optional.of(pergunta));
        when(correcaoRespostaIaService.corrigirResposta("Quanto é 2 + 2?", "4", "Quatro"))
                .thenReturn(correcao);
        when(respostaMapper.toEntity(pedido, pergunta, usuario)).thenReturn(resposta);
        when(respostaRepository.save(resposta)).thenReturn(salva);
        when(respostaMapper.toDto(salva)).thenReturn(respostaEsperada);

        RespostaResponseDto resultado = respostaService.responder(pedido, "teste@email.com");

        assertEquals(90, resposta.getNota());
        assertEquals("Correta", resposta.getFeedbackIa());
        assertEquals(respostaEsperada, resultado);
    }

    @Test
    void responderPerguntaDeOutroUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Usuario proprietario = new Usuario();
        proprietario.setId(2L);
        Materia materia = new Materia();
        materia.setUsuario(proprietario);
        Anotacao anotacao = new Anotacao();
        anotacao.setMateria(materia);
        Pergunta pergunta = new Pergunta();
        pergunta.setAnotacao(anotacao);
        RespostaRequestDto pedido = RespostaRequestDto.builder()
                .perguntaId(2L)
                .conteudo("Resposta")
                .build();

        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(perguntaRepository.findById(2L)).thenReturn(Optional.of(pergunta));

        assertThrows(RecursoNaoEncontradoException.class,
                () -> respostaService.responder(pedido, "teste@email.com"));
        verify(respostaRepository, never()).save(any());
    }

    @Test
    void responderPerguntaInexistente() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        RespostaRequestDto pedido = RespostaRequestDto.builder()
                .perguntaId(99L)
                .conteudo("Resposta")
                .build();
        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(perguntaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> respostaService.responder(pedido, "teste@email.com"));
        verify(correcaoRespostaIaService, never()).corrigirResposta(any(), any(), any());
    }
}
