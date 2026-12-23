package com.estudos.PlataformaEstudos.categoria;

import com.estudos.PlataformaEstudos.database.model.categoria.Categoria;
import com.estudos.PlataformaEstudos.database.repository.categoria.CategoriaRepository;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.dto.categoria.CategoriaRequestDto;
import com.estudos.PlataformaEstudos.dto.categoria.CategoriaResponseDto;
import com.estudos.PlataformaEstudos.exception.categoria.CategoriaEmUsoException;
import com.estudos.PlataformaEstudos.exception.categoria.CategoriaJaCadastradaException;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.categoria.CategoriaMapper;
import com.estudos.PlataformaEstudos.service.categoria.CategoriaService;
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
class CategoriaServiceTest {

    @InjectMocks
    private CategoriaService categoriaService;

    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private CategoriaMapper categoriaMapper;
    @Mock
    private MateriaRepository materiaRepository;

    @Test
    void salvarCategoriaComNomeNovo() {
        CategoriaRequestDto pedido = CategoriaRequestDto.builder()
                .nome("  Programação  ")
                .descricao("Tecnologia")
                .build();
        Categoria categoria = new Categoria();
        Categoria categoriaSalva = new Categoria();
        CategoriaResponseDto respostaEsperada = CategoriaResponseDto.builder()
                .id(1L)
                .nome("Programação")
                .descricao("Tecnologia")
                .build();

        when(categoriaRepository.existsByNomeIgnoreCase("Programação")).thenReturn(false);
        when(categoriaMapper.toEntity(pedido)).thenReturn(categoria);
        when(categoriaRepository.save(categoria)).thenReturn(categoriaSalva);
        when(categoriaMapper.toDto(categoriaSalva)).thenReturn(respostaEsperada);

        CategoriaResponseDto resultado = categoriaService.salvar(pedido);

        assertEquals("Programação", pedido.getNome());
        assertEquals(respostaEsperada, resultado);
        verify(categoriaRepository).save(categoria);
    }

    @Test
    void salvarCategoriaComNomeDuplicado() {
        CategoriaRequestDto pedido = CategoriaRequestDto.builder().nome("Programação").build();
        when(categoriaRepository.existsByNomeIgnoreCase("Programação")).thenReturn(true);

        assertThrows(CategoriaJaCadastradaException.class,
                () -> categoriaService.salvar(pedido));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void atualizarCategoriaQueNaoExiste() {
        CategoriaRequestDto pedido = CategoriaRequestDto.builder().nome("Nova").build();
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> categoriaService.atualizarCategoria(1L, pedido));
        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void deletarCategoriaEmUso() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(materiaRepository.existsByCategoriaId(1L)).thenReturn(true);

        assertThrows(CategoriaEmUsoException.class,
                () -> categoriaService.deletarCategoria(1L));
        verify(categoriaRepository, never()).delete(any());
    }
}
