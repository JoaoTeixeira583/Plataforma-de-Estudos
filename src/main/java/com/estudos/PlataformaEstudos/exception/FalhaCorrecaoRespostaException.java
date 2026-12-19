package com.estudos.PlataformaEstudos.exception;

public class FalhaCorrecaoRespostaException extends RuntimeException{
    public FalhaCorrecaoRespostaException(String mensagem){
        super(mensagem);
    }

    public FalhaCorrecaoRespostaException(String mensagem,Throwable causa){
        super(mensagem,causa);
    }
}
