package com.estudos.PlataformaEstudos.controller.materia;


import com.estudos.PlataformaEstudos.dto.materia.DesempenhoMateriaResponseDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaRequestDto;
import com.estudos.PlataformaEstudos.dto.materia.MateriaResponseDto;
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
}
