package com.estudos.PlataformaEstudos.exception;

import com.estudos.PlataformaEstudos.dto.error.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ApiErrorResponse> handleEmailJaCadastrado(EmailJaCadastradoException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(409)
                .erro("Conflict")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiErrorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest request){
        String mensagem = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> erro.getField() + " : " + erro.getDefaultMessage())
                .collect(Collectors.joining("; "));


        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(400)
                .erro("Bad request")
                .mensagem(mensagem)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiErrorResponse);
    }
}
