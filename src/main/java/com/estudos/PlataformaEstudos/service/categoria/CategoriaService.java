package com.estudos.PlataformaEstudos.service.categoria;

import com.estudos.PlataformaEstudos.database.model.categoria.Categoria;
import com.estudos.PlataformaEstudos.database.repository.categoria.CategoriaRepository;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.dto.categoria.CategoriaRequestDto;
import com.estudos.PlataformaEstudos.dto.categoria.CategoriaResponseDto;
import com.estudos.PlataformaEstudos.exception.categoria.CategoriaEmUsoException;
import com.estudos.PlataformaEstudos.exception.categoria.CategoriaJaCadastradaException;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.categoria.CategoriaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;
    private final MateriaRepository materiaRepository;

    public CategoriaResponseDto salvar(CategoriaRequestDto pedido){
         String nomeNormalizado = pedido.getNome().strip();

         if(categoriaRepository.existsByNomeIgnoreCase(nomeNormalizado)){
             throw new CategoriaJaCadastradaException("Já existe uma categoria com esse nome.");
         }

         pedido.setNome(nomeNormalizado);
         Categoria  categoria = categoriaMapper.toEntity(pedido);

         Categoria categoriaSalva = categoriaRepository.save(categoria);
         return categoriaMapper.toDto(categoriaSalva);
    }

    public List<CategoriaResponseDto> listarCategorias(){
        List<Categoria> categorias = categoriaRepository.findAll();

        List<CategoriaResponseDto> categoriasDto = categorias.stream()
                .map(categoriaMapper::toDto)
                .toList();

        return categoriasDto;
    }

    public CategoriaResponseDto atualizarCategoria(Long id, CategoriaRequestDto pedido) {
        Categoria categoriaExistente = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));

        String nomeNormalizado = pedido.getNome().strip();

        // Verifica se o nome da categoria foi alterado e se já existe outra categoria com o mesmo nome
        if (!categoriaExistente.getNome().equalsIgnoreCase(nomeNormalizado) &&
                categoriaRepository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new CategoriaJaCadastradaException("Já existe uma categoria com esse nome.");
        }

        categoriaExistente.setNome(nomeNormalizado);
        categoriaExistente.setDescricao(pedido.getDescricao());
        Categoria categoriaAtualizada = categoriaRepository.save(categoriaExistente);

        return categoriaMapper.toDto(categoriaAtualizada);
    }

    public void deletarCategoria(Long id) {
        Categoria categoriaExistente = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));

        if (materiaRepository.existsByCategoriaId(id)) {
            throw new CategoriaEmUsoException("Não é possível excluir a categoria pois ela está em uso.");
        }

        categoriaRepository.delete(categoriaExistente);
    }
}

