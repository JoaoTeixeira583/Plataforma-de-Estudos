package com.estudos.PlataformaEstudos.controller.categoria;

import com.estudos.PlataformaEstudos.dto.categoria.CategoriaRequestDto;
import com.estudos.PlataformaEstudos.dto.categoria.CategoriaResponseDto;
import com.estudos.PlataformaEstudos.service.categoria.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CategoriaResponseDto> cadastrar(@RequestBody @Valid  CategoriaRequestDto pedido){
        CategoriaResponseDto categoriaResponseDto = categoriaService.salvar(pedido);

        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaResponseDto);
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDto>> listarCategorias(){
        List<CategoriaResponseDto> categorias = categoriaService.listarCategorias();

        return ResponseEntity.ok(categorias);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{categoriaId}")
    public ResponseEntity<CategoriaResponseDto> atualizarCategoria(@PathVariable Long categoriaId, @RequestBody @Valid CategoriaRequestDto pedido) {
        CategoriaResponseDto categoriaResponseDto = categoriaService.atualizarCategoria(categoriaId, pedido);

        return ResponseEntity.ok(categoriaResponseDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{categoriaId}")
    public ResponseEntity<Void> deletarCategoria(@PathVariable Long categoriaId) {
        categoriaService.deletarCategoria(categoriaId);

        return ResponseEntity.noContent().build();
    }
}
