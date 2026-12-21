package com.estudos.PlataformaEstudos.service.resposta;

import com.estudos.PlataformaEstudos.dto.resposta.CorrecaoRespostaDto;
import com.estudos.PlataformaEstudos.exception.resposta.FalhaCorrecaoRespostaException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class CorrecaoRespostaIaService {

    private final ChatClient chatClient;

    public CorrecaoRespostaIaService(ChatClient.Builder chatClient){
        this.chatClient = chatClient.build();
    }

    public CorrecaoRespostaDto corrigirResposta(String enunciado,String respostaEsperada,String respostaAluno){
        CorrecaoRespostaDto correcao;
        try {
              correcao =  chatClient.prompt()
                    .system(" Você é um tutor responsável por corrigir respostas de alunos.\n" +
                            "    Compare a resposta do aluno com a resposta esperada.\n" +
                            "    Atribua uma nota inteira de 0 a 100.\n" +
                            "    Considere respostas equivalentes, mesmo com palavras diferentes.\n" +
                            "    No feedback, explique os acertos, os erros e o que pode melhorar.\n" +
                            "    Retorne a nota e o feedback.")
                      // monta a mensagem que a ia ira enviar para o usuário
                    .user(user -> user.text("""
                        Enunciado: {enunciado}
                        Resposta esperada: {respostaEsperada}
                        Resposta do aluno: {respostaAluno}
                        """)
                            .param("enunciado", enunciado)
                            .param("respostaEsperada", respostaEsperada)
                            .param("respostaAluno", respostaAluno))
                    .call()
                    .entity(CorrecaoRespostaDto.class);
        }catch (RuntimeException ex){
            throw new FalhaCorrecaoRespostaException("A IA não conseguiu corrigir a resposta. Tente novamente.", ex);
        }

        if(correcao == null
           || correcao.getNota() == null
           || correcao.getNota() < 0
           || correcao.getNota() > 100
           || correcao.getFeedback() == null
           || correcao.getFeedback().isBlank()
        ){
           throw new FalhaCorrecaoRespostaException("A IA não conseguiu corrigir a resposta. Tente novamente.");
        }

        return correcao;
    }
}
