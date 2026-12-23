package com.estudos.PlataformaEstudos.pergunta;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.database.repository.pergunta.PerguntaRepository;
import com.estudos.PlataformaEstudos.database.repository.respostas.RespostaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoRequestDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AnotacaoResponseDto;
import com.estudos.PlataformaEstudos.dto.anotacao.AtualizarAnotacaoRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.AtualizarPerguntaRequestDto;
import com.estudos.PlataformaEstudos.dto.pergunta.PerguntaResponseDto;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaNivel;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaTipo;
import com.estudos.PlataformaEstudos.exception.anotacao.AnotacaoEmUsoException;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.exception.pergunta.PerguntaEmUsoException;
import com.estudos.PlataformaEstudos.mapper.anotacao.AnotacaoMapper;
import com.estudos.PlataformaEstudos.mapper.pergunta.PerguntaMapper;
import com.estudos.PlataformaEstudos.service.anotacao.AnotacaoService;
import com.estudos.PlataformaEstudos.service.pergunta.PerguntaIaService;
import com.estudos.PlataformaEstudos.service.pergunta.PerguntaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PerguntaServiceTest {

    @InjectMocks
    private PerguntaService perguntaService;

    @Mock
    private PerguntaRepository perguntaRepository;
    @Mock
    private AnotacaoRepository anotacaoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private RespostaRepository respostaRepository;
    @Mock
    private PerguntaMapper perguntaMapper;
    @Mock
    private PerguntaIaService perguntaIaService;


    @Test
    public void deletarPerguntaComRespostas(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        String email = "teste@gmail.com";

        Pergunta pergunta = new Pergunta();
        pergunta.setId(2L);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(perguntaRepository.findByIdAndAnotacaoMateriaUsuarioId(2L,1L))
                .thenReturn(Optional.of(pergunta));

        when(respostaRepository.existsByPerguntaId(2L))
                .thenReturn(true);

        assertThrows(PerguntaEmUsoException.class, () ->
                perguntaService.deletarPergunta(2L, email));

        verify(perguntaRepository, never()).delete(pergunta);
    }

    @Test
    public void deletarPerguntaSemRespostas(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Pergunta pergunta = new Pergunta();
        pergunta.setId(2L);

        String email = "teste@gmail.com";

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(perguntaRepository.findByIdAndAnotacaoMateriaUsuarioId(2L,1L))
                .thenReturn(Optional.of(pergunta));

        when(respostaRepository.existsByPerguntaId(2L))
                .thenReturn(false);

        perguntaService.deletarPergunta(2L, email);

        verify(perguntaRepository).delete(pergunta);
    }

    @Test
    public void atualizarPerguntaComRespostas(){
       Usuario usuario = new Usuario();
        usuario.setId(1L);

        Pergunta pergunta = new Pergunta();
        pergunta.setId(2L);

        String email = "teste@gmail.com";

        AtualizarPerguntaRequestDto atualizarPerguntaRequestDto = AtualizarPerguntaRequestDto.builder()
                .enunciado("Nova pergunta")
                .nivel(PerguntaNivel.DIFICIL)
                .tipo(PerguntaTipo.ABERTA)
                .respostaEsperada("Resposta esperada")
                .build();

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(perguntaRepository.findByIdAndAnotacaoMateriaUsuarioId(2L,1L))
                .thenReturn(Optional.of(pergunta));

        when(respostaRepository.existsByPerguntaId(2L))
                .thenReturn(true);

        assertThrows(PerguntaEmUsoException.class, () ->
                perguntaService.atualizarPergunta(2L, atualizarPerguntaRequestDto, email));

        verify(perguntaRepository, never()).save(any());
    }

    @Test
    public void atualizarPerguntaSemRespostas(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Pergunta pergunta = new Pergunta();
        pergunta.setId(2L);

        Anotacao anotacao = new Anotacao();
        anotacao.setId(3L);
        pergunta.setAnotacao(anotacao);

        String email = "teste@gmail.com";

        AtualizarPerguntaRequestDto atualizarPerguntaRequestDto = AtualizarPerguntaRequestDto.builder()
                .enunciado("Nova pergunta")
                .nivel(PerguntaNivel.DIFICIL)
                .tipo(PerguntaTipo.ABERTA)
                .respostaEsperada("Resposta esperada")
                .build();

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(perguntaRepository.findByIdAndAnotacaoMateriaUsuarioId(2L,1L))
                .thenReturn(Optional.of(pergunta));

        when(respostaRepository.existsByPerguntaId(2L))
                .thenReturn(false);

        when(perguntaRepository.save(any(Pergunta.class)))
                .thenReturn(pergunta);



        PerguntaResponseDto respostaEsperada = PerguntaResponseDto.builder()
                .id(2L)
                .enunciado("Nova pergunta")
                .nivel(PerguntaNivel.DIFICIL)
                .tipo(PerguntaTipo.ABERTA)
                .anotacaoId(3L)
                .build();

        when(perguntaMapper.toDto(pergunta, anotacao))
                .thenReturn(respostaEsperada);

        perguntaService.atualizarPergunta(2L, atualizarPerguntaRequestDto, email);

        verify(perguntaRepository).save(any());
    }
}