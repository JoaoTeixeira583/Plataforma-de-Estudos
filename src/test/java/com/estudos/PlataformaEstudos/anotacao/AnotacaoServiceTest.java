package com.estudos.PlataformaEstudos.anotacao;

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
import com.estudos.PlataformaEstudos.service.anotacao.AnotacaoService;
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
public class AnotacaoServiceTest {

    // cria a instância real da classe
    @InjectMocks
    private AnotacaoService anotacaoService;

    // cria uma versão simulada de uma dependência da classe
    @Mock
    private AnotacaoRepository anotacaoRepository;
    @Mock
    private MateriaRepository materiaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private AnotacaoMapper anotacaoMapper;
    @Mock
    private PerguntaRepository perguntaRepository;

    @Test
    public void salvarAnotacaoEmMateriaPropria(){
        Usuario usuario = new Usuario();
        Materia  materia = new Materia();

        usuario.setId(1L);
        materia.setId(2L);

        materia.setUsuario(usuario);

        AnotacaoRequestDto anotacaoRequestDto = new AnotacaoRequestDto();
        anotacaoRequestDto.setTitulo("Anotacao em Materia Propria");
        anotacaoRequestDto.setConteudo("Conteúdo da anotação");
        anotacaoRequestDto.setMateriaId(materia.getId());

        String email = "teste@email.com";

        // when indica qual chamada será simulada
        // define o resultado dessa chamada simulada
        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));


        when(materiaRepository.findByIdAndUsuarioId(2L, 1L))
                .thenReturn(Optional.of(materia));

        Anotacao anotacao = new Anotacao();

        when(anotacaoMapper.toEntity(anotacaoRequestDto,materia))
                .thenReturn(anotacao);

        when(anotacaoRepository.save(anotacao))
                .thenReturn(anotacao);

        AnotacaoResponseDto anotacaoResponseDto = AnotacaoResponseDto.builder()
                .id(3L)
                .titulo("Anotacao em Materia Propria")
                .conteudo("Conteúdo da anotação")
                .materiaId(2L)
                .build();

        when(anotacaoMapper.toDto(anotacao))
                .thenReturn(anotacaoResponseDto);

        AnotacaoResponseDto resultado = anotacaoService.salvar(anotacaoRequestDto, email);

        // verifica se o resultado do método é igual ao esperado
        assertEquals(anotacaoResponseDto, resultado);
        // verifica se o service foi chamado com os parâmetros corretos
        verify(anotacaoRepository).save(anotacao);
    }

    @Test
    public void salvarAnotacaoEmMateriaDeOutroUsuario(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        AnotacaoRequestDto anotacaoRequestDto = AnotacaoRequestDto.builder()
                .titulo("Anotacao em Materia de Outro Usuario")
                .conteudo("Conteúdo da anotação")
                .materiaId(2L)
                .build();

        String email = "teste@email.com";

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(materiaRepository.findByIdAndUsuarioId(2L, 1L))
                .thenReturn(Optional.empty());

        // verifica se lança a exceção esperada
        assertThrows(RecursoNaoEncontradoException.class, () ->
                anotacaoService.salvar(anotacaoRequestDto, email)
        );

        // verifica se não tentou salvar a anotação
        verify(anotacaoRepository, never()).save(any());
    }

    @Test
    public void deletarAnotacaoComPerguntas(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        String email =  "teste@email.com";

        Anotacao anotacao = new Anotacao();
        anotacao.setId(3L);

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(anotacaoRepository.findByIdAndMateriaUsuarioId(3L, 1L))
                .thenReturn(Optional.of(anotacao));

        when(perguntaRepository.existsByAnotacaoId(3L))
                .thenReturn(true);

        assertThrows(AnotacaoEmUsoException.class, () ->
                anotacaoService.deletarAnotacao(3L, email)
        );

        verify(anotacaoRepository, never()).delete(any());
    }

    @Test
    public void deletarAnotacaoSemPerguntas(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Anotacao anotacao = new Anotacao();
        anotacao.setId(3L);

        String email =  "teste@email.com";

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(anotacaoRepository.findByIdAndMateriaUsuarioId(3L, 1L))
                .thenReturn(Optional.of(anotacao));

        // verifica se a anotação foi deletada
        anotacaoService.deletarAnotacao(3L, email);
        verify(anotacaoRepository).delete(anotacao);
    }

    @Test
    public void atualizarAnotacaoDeOutroUsuario(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        Anotacao anotacao = new Anotacao();
        anotacao.setId(3L);

        AtualizarAnotacaoRequestDto anotacaoRequestDto = AtualizarAnotacaoRequestDto.builder()
                .titulo("Anotacao Atualizada")
                .conteudo("Conteúdo atualizado da anotação")
                .build();

        String email =  "teste@email.com";

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(anotacaoRepository.findByIdAndMateriaUsuarioId(3L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () ->
                anotacaoService.atualizarAnotacao(3L, anotacaoRequestDto, email)
        );

        verify(anotacaoRepository, never()).save(any());
    }

    @Test
    public void atualizarAnotacaoPropria() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("teste@email.com");

        Materia materia = new Materia();
        materia.setId(2L);
        materia.setUsuario(usuario);

        Anotacao anotacao = new Anotacao();
        anotacao.setId(3L);
        anotacao.setTitulo("Título original");
        anotacao.setConteudo("Conteúdo original");
        anotacao.setMateria(materia);

        AtualizarAnotacaoRequestDto pedido = AtualizarAnotacaoRequestDto.builder()
                .titulo("Título atualizado")
                .conteudo("Conteúdo atualizado")
                .build();

        String email = usuario.getEmail();

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.of(usuario));

        when(anotacaoRepository.findByIdAndMateriaUsuarioId(3L, 1L))
                .thenReturn(Optional.of(anotacao));

        when(anotacaoRepository.save(anotacao))
                .thenReturn(anotacao);

        AnotacaoResponseDto respostaEsperada = AnotacaoResponseDto.builder()
                .id(3L)
                .titulo("Título atualizado")
                .conteudo("Conteúdo atualizado")
                .materiaId(2L)
                .build();

        when(anotacaoMapper.toDto(anotacao))
                .thenReturn(respostaEsperada);

        AnotacaoResponseDto resultado =
                anotacaoService.atualizarAnotacao(3L, pedido, email);


        //foi alterdado o título e o conteúdo da anotação
        assertEquals(pedido.getTitulo(), anotacao.getTitulo());
        assertEquals(pedido.getConteudo(), anotacao.getConteudo());

        // verifica se o resultado do método é igual ao esperado
        assertEquals(pedido.getTitulo(), resultado.getTitulo());
        assertEquals(pedido.getConteudo(), resultado.getConteudo());

        verify(anotacaoRepository).save(anotacao);
    }
}
