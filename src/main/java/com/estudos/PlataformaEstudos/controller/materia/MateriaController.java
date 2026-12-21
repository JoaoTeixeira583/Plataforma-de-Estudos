package com.estudos.PlataformaEstudos.controller.materia;


import com.estudos.PlataformaEstudos.dto.categoria.AlterarCategoriaRequestDto;
import com.estudos.PlataformaEstudos.dto.materia.DesempenhoMateriaResponseDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaRequestDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaResponseDto;
import com.estudos.PlataformaEstudos.dto.materia.RenomearMateriaRequestDto;
import com.estudos.PlataformaEstudos.service.materia.MateriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/materias")
@RequiredArgsConstructor
public class MateriaController {

    private final MateriaService materiaService;

    @PostMapping
    public ResponseEntity<MateriaResponseDto> cadastrar(@RequestBody @Valid MateriaRequestDto materiaRequestDto, @AuthenticationPrincipal UserDetails userDetails){
        MateriaResponseDto materia = materiaService.salvar(materiaRequestDto, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(materia);
    }

    @GetMapping
    public ResponseEntity<List<MateriaResponseDto>> listarMinhasMaterias(@AuthenticationPrincipal UserDetails userDetails){
        List<MateriaResponseDto> materias = materiaService.listarMinhasMaterias(userDetails.getUsername());

        return ResponseEntity.ok(materias);
    }

    @GetMapping("/{materiaId}/desempenho")
    public ResponseEntity<DesempenhoMateriaResponseDto> consultarDesempenho(@PathVariable Long materiaId,@AuthenticationPrincipal UserDetails userDetails){
        DesempenhoMateriaResponseDto desempenho = materiaService.consultarDesempenho(materiaId, userDetails.getUsername());

        return ResponseEntity.ok(desempenho);
    }

    @PatchMapping("/{materiaId}/categoria")
    public ResponseEntity<MateriaResponseDto> alterarCategoria(@PathVariable Long materiaId, @RequestBody @Valid AlterarCategoriaRequestDto requestDto, @AuthenticationPrincipal UserDetails userDetails){
        MateriaResponseDto materia = materiaService.alterarCategoria(materiaId, requestDto, userDetails.getUsername());

        return ResponseEntity.ok(materia);
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<MateriaResponseDto>> listarMateriasPorCategoria(@PathVariable Long categoriaId, @AuthenticationPrincipal UserDetails userDetails){
        List<MateriaResponseDto> materias = materiaService.listarPorCategoria(categoriaId, userDetails.getUsername());

        return ResponseEntity.ok(materias);
    }

    @PatchMapping("/{materiaId}/nome")
    public ResponseEntity<MateriaResponseDto> renomearMateria(@PathVariable Long materiaId, @RequestBody @Valid RenomearMateriaRequestDto renomearMateriaRequestDto, @AuthenticationPrincipal UserDetails userDetails){
        MateriaResponseDto materia = materiaService.renomearMateria(materiaId, renomearMateriaRequestDto, userDetails.getUsername());

        return ResponseEntity.ok(materia);
    }

    @DeleteMapping("/{materiaId}")
    public ResponseEntity<Void> deletarMateria(@PathVariable Long materiaId, @AuthenticationPrincipal UserDetails userDetails){
        materiaService.deletarMateria(materiaId, userDetails.getUsername());

        return ResponseEntity.noContent().build();
    }
}
