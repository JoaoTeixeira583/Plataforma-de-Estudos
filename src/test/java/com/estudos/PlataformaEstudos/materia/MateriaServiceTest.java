package com.estudos.PlataformaEstudos.materia;

import com.estudos.PlataformaEstudos.database.model.categoria.Categoria;
import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.model.resposta.Resposta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.categoria.CategoriaRepository;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.database.repository.respostas.RespostaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.materia.DesempenhoMateriaResponseDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaRequestDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaResponseDto;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.exception.materia.MateriaEmUsoException;
import com.estudos.PlataformaEstudos.exception.materia.MateriaJaCadastradaException;
import com.estudos.PlataformaEstudos.mapper.materia.MateriaMapper;
import com.estudos.PlataformaEstudos.service.materia.MateriaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MateriaServiceTest {

    @InjectMocks
    private MateriaService materiaService;
    @Mock
    private MateriaRepository materiaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private MateriaMapper materiaMapper;
    @Mock
    private RespostaRepository respostaRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private AnotacaoRepository anotacaoRepository;

    @Test
    void salvarMateriaComCategoria() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Categoria categoria = new Categoria();
        categoria.setId(2L);
        Materia materia = new Materia();
        Materia materiaSalva = new Materia();
        MateriaRequestDto pedido = MateriaRequestDto.builder()
                .nome("  Matemática  ")
                .categoriaId(2L)
                .build();
        MateriaResponseDto resposta = MateriaResponseDto.builder().id(3L).nome("matemática").build();

        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(materiaRepository.existsByUsuarioIdAndNomeIgnoreCase(1L, "matemática")).thenReturn(false);
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(materiaMapper.toEntity(pedido, usuario)).thenReturn(materia);
        when(materiaRepository.save(materia)).thenReturn(materiaSalva);
        when(materiaMapper.toDto(materiaSalva)).thenReturn(resposta);

        MateriaResponseDto resultado = materiaService.salvar(pedido, "teste@email.com");

        assertEquals("matemática", pedido.getNome());
        assertEquals(categoria, materia.getCategoria());
        assertEquals(resposta, resultado);
    }

    @Test
    void salvarMateriaComNomeDuplicado() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        MateriaRequestDto pedido = MateriaRequestDto.builder().nome("Português").build();
        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(materiaRepository.existsByUsuarioIdAndNomeIgnoreCase(1L, "português")).thenReturn(true);

        assertThrows(MateriaJaCadastradaException.class,
                () -> materiaService.salvar(pedido, "teste@email.com"));
        verify(materiaRepository, never()).save(any());
    }

    @Test
    void consultarDesempenhoCalculaAcertosErrosEMedia() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Resposta resposta1 = new Resposta();
        resposta1.setNota(80);
        Resposta resposta2 = new Resposta();
        resposta2.setNota(50);

        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(materiaRepository.existsByIdAndUsuarioId(3L, 1L)).thenReturn(true);
        when(respostaRepository.findByPergunta_Anotacao_Materia_IdAndPergunta_Anotacao_Materia_Usuario_Id(3L, 1L))
                .thenReturn(List.of(resposta1, resposta2));

        DesempenhoMateriaResponseDto resultado =
                materiaService.consultarDesempenho(3L, "teste@email.com");

        assertEquals(2, resultado.getTotalRespostas());
        assertEquals(1, resultado.getAcertos());
        assertEquals(1, resultado.getErros());
        assertEquals(65.0, resultado.getMediaNotas());
    }

    @Test
    void consultarDesempenhoMateriaDeOutroUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(materiaRepository.existsByIdAndUsuarioId(3L, 1L)).thenReturn(false);

        assertThrows(RecursoNaoEncontradoException.class,
                () -> materiaService.consultarDesempenho(3L, "teste@email.com"));
    }

    @Test
    void deletarMateriaComAnotacoes() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Materia materia = new Materia();
        materia.setId(3L);
        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(materiaRepository.findByIdAndUsuarioId(3L, 1L)).thenReturn(Optional.of(materia));
        when(anotacaoRepository.existsByMateriaId(3L)).thenReturn(true);

        assertThrows(MateriaEmUsoException.class,
                () -> materiaService.deletarMateria(3L, "teste@email.com"));
        verify(materiaRepository, never()).delete(any());
    }

    @Test
    void deletarMateriaSemAnotacoes() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Materia materia = new Materia();
        materia.setId(3L);
        when(usuarioRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(materiaRepository.findByIdAndUsuarioId(3L, 1L)).thenReturn(Optional.of(materia));
        when(anotacaoRepository.existsByMateriaId(3L)).thenReturn(false);

        materiaService.deletarMateria(3L, "teste@email.com");

        verify(materiaRepository).delete(materia);
    }
}
