package com.estudos.PlataformaEstudos.exception.conversa;

public class FalhaRespostaTutorException extends RuntimeException{
    public FalhaRespostaTutorException(String mensagem){
        super(mensagem);
    }

    public FalhaRespostaTutorException(String mensagem, Throwable causa){
        super(mensagem,causa);
    }
}
