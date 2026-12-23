package com.estudos.PlataformaEstudos.conversa;

import com.estudos.PlataformaEstudos.database.model.conversa.Conversa;
import com.estudos.PlataformaEstudos.database.model.conversa.MensagemChat;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.conversa.ConversaRepository;
import com.estudos.PlataformaEstudos.database.repository.conversa.MensagemChatRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.conversa.MensagemChatRequestDto;
import com.estudos.PlataformaEstudos.dto.conversa.MensagemChatResponseDto;
import com.estudos.PlataformaEstudos.enums.conversa.PapelMensagem;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.exception.conversa.FalhaRespostaTutorException;
import com.estudos.PlataformaEstudos.mapper.conversa.MensagemMapper;
import com.estudos.PlataformaEstudos.service.conversa.TutorChatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
import java.util.function.Consumer;

import org.mockito.ArgumentCaptor;


import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(MockitoExtension.class)
public class TutorChatServiceTest {


    private TutorChatService tutorChatService;

    @Mock
    private ChatClient.Builder chatClientBuilder;
    @Mock
    private ChatClient chatClient;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private ConversaRepository conversaRepository;
    @Mock
    private MensagemChatRepository mensagemChatRepository;
    @Mock
    private AnotacaoRepository anotacaoRepository;
    @Mock
    private MensagemMapper mensagemMapper;

    @BeforeEach
    public void configurar() {
        when(chatClientBuilder.build()).thenReturn(chatClient);

        tutorChatService = new TutorChatService(
                chatClientBuilder,
                usuarioRepository,
                conversaRepository,
                mensagemChatRepository,
                anotacaoRepository,
                mensagemMapper
        );
    }

    @Test
    public void enviarMensagemComRespostaIaVaziaDeveLancarExcecao() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("teste@email.com");

        Conversa conversa = new Conversa();
        conversa.setId(2L);
        conversa.setTitulo("Conversa de teste");
        conversa.setUsuario(usuario);

        MensagemChatRequestDto pedido = new MensagemChatRequestDto();
        pedido.setConteudo("Explique uma equação de primeiro grau.");

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));

        when(conversaRepository.findByIdAndUsuarioId(2L, 1L))
                .thenReturn(Optional.of(conversa));

        when(mensagemChatRepository.findByConversaIdOrderByCriadaEmAsc(2L))
                .thenReturn(List.of());

        when(anotacaoRepository.findByMateria_Usuario_Id(1L))
                .thenReturn(List.of());

        ChatClient.ChatClientRequestSpec requisicao = mock(ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec respostaIa = mock(ChatClient.CallResponseSpec.class);

        when(chatClient.prompt()).thenReturn(requisicao);
        when(requisicao.system(anyString())).thenReturn(requisicao);
        when(requisicao.user(any(Consumer.class))).thenReturn(requisicao);
        when(requisicao.call()).thenReturn(respostaIa);
        when(respostaIa.content()).thenReturn("");

        // Verifica a exceção
        assertThrows(FalhaRespostaTutorException.class, () ->
                tutorChatService.enviarMensagem(2L, pedido, usuario.getEmail())
        );

        verify(respostaIa).content();

        // Confirma que apenas a mensagem do usuário tentou ser salva
        ArgumentCaptor<MensagemChat> captor = ArgumentCaptor.forClass(MensagemChat.class);

        verify(mensagemChatRepository, times(1)).save(captor.capture());

        assertEquals(PapelMensagem.USUARIO, captor.getValue().getPapel());
    }

    @Test
    public void enviarMensagemComFalhaNaIaDeveLancarExcecao(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("teste@email.com");

        Conversa conversa = new Conversa();
        conversa.setId(2L);
        conversa.setTitulo("Conversa de teste");
        conversa.setUsuario(usuario);

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));

        when(conversaRepository.findByIdAndUsuarioId(2L, 1L))
                .thenReturn(Optional.of(conversa));

        ChatClient.ChatClientRequestSpec requisicao = mock(ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec respostaIa = mock(ChatClient.CallResponseSpec.class);

        when(chatClient.prompt()).thenReturn(requisicao);
        when(requisicao.system(anyString())).thenReturn(requisicao);
        when(requisicao.user(any(Consumer.class))).thenReturn(requisicao);
        when(requisicao.call()).thenReturn(respostaIa);
        when(respostaIa.content()).thenThrow(new RuntimeException("Falha no Ollama"));

        MensagemChatRequestDto pedido = new MensagemChatRequestDto();
        pedido.setConteudo("Explique uma equação de primeiro grau.");

        assertThrows(FalhaRespostaTutorException.class, () ->
                tutorChatService.enviarMensagem(2L, pedido, usuario.getEmail())
        );

        verify(respostaIa).content();
        verify(mensagemChatRepository, times(1))
                .save(any(MensagemChat.class));
    }

    @Test
    public void enviarMensagemComSucessoDeveSalvarResposta(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("teste@email.com");

        Conversa conversa = new Conversa();
        conversa.setId(2L);
        conversa.setTitulo("Conversa de teste");
        conversa.setUsuario(usuario);

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));

        when(conversaRepository.findByIdAndUsuarioId(2L, 1L))
                .thenReturn(Optional.of(conversa));

        MensagemChatRequestDto pedido = new MensagemChatRequestDto();
        pedido.setConteudo("Explique uma equação de primeiro grau.");

        ChatClient.ChatClientRequestSpec requisicao = mock(ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec respostaIa = mock(ChatClient.CallResponseSpec.class);

        when(chatClient.prompt()).thenReturn(requisicao);
        when(requisicao.system(anyString())).thenReturn(requisicao);
        when(requisicao.user(any(Consumer.class))).thenReturn(requisicao);
        when(requisicao.call()).thenReturn(respostaIa);
        when(respostaIa.content()).thenReturn("Uma equação de primeiro grau...");

        when(mensagemChatRepository.save(any(MensagemChat.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MensagemChatResponseDto responseDto = MensagemChatResponseDto.builder()
                        .conversaId(2L)
                        .resposta("Uma equação de primeiro grau...")
                        .criadaEm(LocalDateTime.now())
                        .build();

        when(mensagemMapper.toDto(any(MensagemChat.class)))
                .thenReturn(responseDto);

        MensagemChatResponseDto resultado = tutorChatService.enviarMensagem(2L, pedido, usuario.getEmail());
        assertEquals(responseDto, resultado);
        // Verifica se o serviço solicitou o conteúdo da resposta da IA.
        verify(respostaIa).content();
        verify(mensagemChatRepository, times(2))
                .save(any(MensagemChat.class));
        verify(conversaRepository).save(any(Conversa.class));
    }

    @Test
    public void enviarMensagemEmConversaDeOutroUsuarioDeveLancarExcecao(){
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("joao@email.com");

        when(usuarioRepository.findByEmail(usuario.getEmail()))
                .thenReturn(Optional.of(usuario));

        when(conversaRepository.findByIdAndUsuarioId(1L, 1L))
                .thenReturn(Optional.empty());

        MensagemChatRequestDto pedido = new MensagemChatRequestDto();
        pedido.setConteudo("Explique uma equação de primeiro grau.");

        assertThrows(RecursoNaoEncontradoException.class, () ->
                tutorChatService.enviarMensagem(1L, pedido, usuario.getEmail())
        );

        verify(mensagemChatRepository, never()).save(any(MensagemChat.class));
        verify(chatClient, never()).prompt();
    }
}
