package com.estudos.PlataformaEstudos.service.conversa;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.conversa.Conversa;
import com.estudos.PlataformaEstudos.database.model.conversa.MensagemChat;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.conversa.ConversaRepository;
import com.estudos.PlataformaEstudos.database.repository.conversa.MensagemChatRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.conversa.HistoricoMensagemResponseDto;
import com.estudos.PlataformaEstudos.dto.conversa.MensagemChatRequestDto;
import com.estudos.PlataformaEstudos.dto.conversa.MensagemChatResponseDto;
import com.estudos.PlataformaEstudos.enums.conversa.PapelMensagem;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.exception.conversa.FalhaRespostaTutorException;
import com.estudos.PlataformaEstudos.mapper.conversa.MensagemMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.stringtemplate.v4.ST;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TutorChatService {

    private final ChatClient  chatClient;
    private final UsuarioRepository usuarioRepository;
    private final ConversaRepository conversaRepository;
    private final MensagemChatRepository mensagemChatRepository;
    private final AnotacaoRepository anotacaoRepository;
    private final MensagemMapper mensagemMapper;

    public TutorChatService(ChatClient.Builder chatClient,
                            UsuarioRepository usuarioRepository,
                            ConversaRepository conversaRepository,
                            MensagemChatRepository mensagemChatRepository,
                            AnotacaoRepository anotacaoRepository,
                            MensagemMapper mensagemMapper
                            ) {
        this.chatClient = chatClient.build();
        this.usuarioRepository = usuarioRepository;
        this.conversaRepository = conversaRepository;
        this.mensagemChatRepository = mensagemChatRepository;
        this.anotacaoRepository = anotacaoRepository;
        this.mensagemMapper = mensagemMapper;
    }

    @Transactional
    public MensagemChatResponseDto enviarMensagem(Long conversaId, MensagemChatRequestDto pedido,String email){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Conversa conversa = conversaRepository.findByIdAndUsuarioId(conversaId,usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conversa não encontrada."));

        if(conversa.getTitulo() == null || conversa.getTitulo().isBlank()){
            String titulo = pedido.getConteudo();

            String tituloNormalizado = titulo
                    .strip()
                    // definir um tamanho máximo de 100 caracteres para o título
                    // e também extrai o texto até esse limite, caso seja maior
                    .substring(0, Math.min(100, pedido.getConteudo().strip().length()));

            conversa.setTitulo(tituloNormalizado);
        }

        MensagemChat mensagemChat = new MensagemChat();
        mensagemChat.setConteudo(pedido.getConteudo());
        mensagemChat.setPapel(PapelMensagem.USUARIO);
        mensagemChat.setConversa(conversa);

        MensagemChat mensagemSalva = mensagemChatRepository.save(mensagemChat);
        List<MensagemChat> historicoMensagem = mensagemChatRepository.findByConversaIdOrderByCriadaEmAsc(conversaId);

        List<Anotacao> anotacoesUsuario = anotacaoRepository.findByMateria_Usuario_Id(usuario.getId());

        // stringBuilder para fazer a montagem de texto aos poucos
        StringBuilder stringBuilder = new StringBuilder();
        for (Anotacao anotacao : anotacoesUsuario) {
               stringBuilder.append(anotacao.getTitulo());
               stringBuilder.append("\n");
               stringBuilder.append(anotacao.getConteudo());
               stringBuilder.append("\n\n");
        }
        // guardar numa variavel com o stringBuilder
        // transformar em uma string
        String mensagem = stringBuilder.toString();

        StringBuilder stringBuilderHistorico = new StringBuilder();
        for(MensagemChat mensagemChat1  : historicoMensagem){
            stringBuilderHistorico.append(mensagemChat1.getPapel());
            stringBuilderHistorico.append("\n");
            stringBuilderHistorico.append(mensagemChat1.getConteudo());
            stringBuilderHistorico.append("\n\n");
        }
        String historico = stringBuilderHistorico.toString();

        String mensagemAssistente;
        try {
            mensagemAssistente = chatClient.prompt()
                    .system("""
                       Você é um tutor de estudos que conversa com o aluno em português.

                       Use as anotações como base para responder.
                       Considere o histórico para manter a continuidade da conversa.
                       Responda diretamente à última mensagem do aluno.
                       Evite repetir explicações já dadas.
                       Não comece com saudações como "Olá" ou "Vamos entender".
                       Quando o aluno pedir um exemplo, apresente apenas o exemplo solicitado.
                       Explique de forma clara, respeitosa e didática.
                       Se faltar informação no material, informe isso.
                       Não acrescente perguntas automáticas ou resumos ao final.
                       """)
                    .user(user -> user.text("""
                        Material de estudo do aluno:
                        {material}

                        Histórico da conversa:
                        {historico}

                        Responda à última mensagem do aluno considerando o material de estudo
                        e o contexto da conversa.
                """)
                            .param("material", mensagem)
                            .param("historico", historico))
                    .call()
                    .content();
        } catch (RuntimeException ex){
            throw new FalhaRespostaTutorException("O tutor não conseguiu gerar uma resposta. Tente novamente.",ex);
        }

        if(mensagemAssistente == null || mensagemAssistente.isBlank()){
            throw new FalhaRespostaTutorException("O tutor não conseguiu gerar uma resposta. Tente novamente.");
        }

        MensagemChat mensagemAssistenteSalva = new MensagemChat();
        mensagemAssistenteSalva.setConteudo(mensagemAssistente);
        mensagemAssistenteSalva.setPapel(PapelMensagem.ASSISTENTE);
        mensagemAssistenteSalva.setConversa(conversa);

        MensagemChat mensagemChatSalva = mensagemChatRepository.save(mensagemAssistenteSalva);

        conversa.setAtualizadaEm(LocalDateTime.now());
        Conversa conversaAtualizada = conversaRepository.save(conversa);

        return mensagemMapper.toDto(mensagemChatSalva);
    }

    public List<HistoricoMensagemResponseDto> listarHistorico(Long conversaId, String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Conversa conversa = conversaRepository.findByIdAndUsuarioId(conversaId,usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conversa não encontrada."));

        List<MensagemChat> historicoMensagem = mensagemChatRepository.findByConversaIdOrderByCriadaEmAsc(conversa.getId());

        List<HistoricoMensagemResponseDto> historicoDto = historicoMensagem.stream()
                .map(mensagemMapper::toHistoricoDto)
                .toList();

        return historicoDto;
    }

}
