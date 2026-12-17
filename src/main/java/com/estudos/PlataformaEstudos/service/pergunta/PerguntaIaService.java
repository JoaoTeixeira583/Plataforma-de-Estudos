package com.estudos.PlataformaEstudos.service.pergunta;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.dto.pergunta.GerarPerguntasRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class PerguntaIaService {

    private final ChatClient chatClient;

    public PerguntaIaService(ChatClient.Builder builder){
        this.chatClient = builder.build();
    }

    public String gerarPergunta(Anotacao anotacao, GerarPerguntasRequestDto pedido){
        return chatClient.prompt()
                .system(
                        """
                        Você é um tutor que cria perguntas de estudo.
                        Use somente as informações do material fornecido.
                        Retorne apenas um JSON com a propriedade "perguntas".
                        Cada pergunta deve conter "enunciado" e "respostaEsperada".
                        """
                )
                // monta o pedido usando os dados do pedidos
                .user(user -> user.text("""
                        Material:
                        {conteudo}

                        Gere {quantidade} perguntas.
                        Nível: {nivel}
                        Tipo: {tipo}
                        """)
                        // fornece os valores para substituir o user
                        .param("conteudo", anotacao.getConteudo())
                        .param("quantidade", pedido.getQuantidade())
                        .param("nivel", pedido.getNivel().name())
                        .param("tipo", pedido.getTipo().name()))
                .call()
                .content();
    }
}
