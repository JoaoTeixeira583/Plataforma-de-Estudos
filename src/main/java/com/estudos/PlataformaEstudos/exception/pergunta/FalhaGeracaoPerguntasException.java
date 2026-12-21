package com.estudos.PlataformaEstudos.exception.pergunta;

public class FalhaGeracaoPerguntasException extends RuntimeException{
    public FalhaGeracaoPerguntasException(String mensagem){
        super(mensagem);
    }

    // guardar a exceção original que aconteceu durante a chamada ao Ollama
    public FalhaGeracaoPerguntasException(String mensagem,Throwable causa){
        super(mensagem,causa);
    }
}
