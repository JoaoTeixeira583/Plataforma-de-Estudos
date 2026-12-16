package com.estudos.PlataformaEstudos.exception;


public class EmailJaCadastradoException extends RuntimeException {
    public EmailJaCadastradoException(String email) {
        super("O e-mail já está cadastrado: " + email);
    }
}
