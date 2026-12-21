package com.estudos.PlataformaEstudos.exception.handler;

import com.estudos.PlataformaEstudos.dto.error.ApiErrorResponse;
import com.estudos.PlataformaEstudos.exception.anotacao.AnotacaoEmUsoException;
import com.estudos.PlataformaEstudos.exception.categoria.CategoriaEmUsoException;
import com.estudos.PlataformaEstudos.exception.categoria.CategoriaJaCadastradaException;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.exception.conversa.FalhaRespostaTutorException;
import com.estudos.PlataformaEstudos.exception.materia.MateriaEmUsoException;
import com.estudos.PlataformaEstudos.exception.materia.MateriaJaCadastradaException;
import com.estudos.PlataformaEstudos.exception.pergunta.FalhaGeracaoPerguntasException;
import com.estudos.PlataformaEstudos.exception.pergunta.PerguntaEmUsoException;
import com.estudos.PlataformaEstudos.exception.resposta.FalhaCorrecaoRespostaException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {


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

    @ExceptionHandler(MateriaJaCadastradaException.class)
    public ResponseEntity<ApiErrorResponse> handleMateriaJaCadastrada(MateriaJaCadastradaException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(409)
                .erro("Conflict")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiErrorResponse);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> handleRecursoNaoEncontrado( RecursoNaoEncontradoException ex,HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(404)
                .erro("Recurso não encontrado")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiErrorResponse);
    }

    @ExceptionHandler(FalhaGeracaoPerguntasException.class)
    public ResponseEntity<ApiErrorResponse> handleFalhaGeracaoPergunta(FalhaGeracaoPerguntasException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(502)
                .erro("Bad Gateway")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(apiErrorResponse);
    }

    @ExceptionHandler(FalhaCorrecaoRespostaException.class)
    public ResponseEntity<ApiErrorResponse> handleCorrecaoResposta(FalhaCorrecaoRespostaException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(502)
                .erro("Bad Gateway")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(apiErrorResponse);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(401)
                .erro("Unauthorized")
                .mensagem("E-mail ou senha inválidos.")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiErrorResponse);
    }

    @ExceptionHandler(FalhaRespostaTutorException.class)
    public ResponseEntity<ApiErrorResponse> handleFalhaRespostaTutor(FalhaRespostaTutorException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(502)
                .erro("Bad Gateway")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(apiErrorResponse);
    }

    @ExceptionHandler(CategoriaJaCadastradaException.class)
    public ResponseEntity<ApiErrorResponse> handleCategoriaJaCadastrada(CategoriaJaCadastradaException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(409)
                .erro("Conflict")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiErrorResponse);
    }

    @ExceptionHandler(CategoriaEmUsoException.class)
    public ResponseEntity<ApiErrorResponse> handleCategoriaEmUso(CategoriaEmUsoException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(409)
                .erro("Conflict")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiErrorResponse);
    }

    @ExceptionHandler(MateriaEmUsoException.class)
    public ResponseEntity<ApiErrorResponse> handleMateriaEmUso(MateriaEmUsoException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(409)
                .erro("Conflict")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiErrorResponse);
    }

    @ExceptionHandler(AnotacaoEmUsoException.class)
    public ResponseEntity<ApiErrorResponse> handleAnotacaoEmUso(AnotacaoEmUsoException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(409)
                .erro("Conflict")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiErrorResponse);
    }

    @ExceptionHandler(PerguntaEmUsoException.class)
    public ResponseEntity<ApiErrorResponse> handlePerguntaEmUso(PerguntaEmUsoException ex, HttpServletRequest request){
        ApiErrorResponse apiErrorResponse = ApiErrorResponse.builder()
                .dataHorarioErro(LocalDateTime.now())
                .status(409)
                .erro("Conflict")
                .mensagem(ex.getMessage())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiErrorResponse);
    }
}
