package com.estudos.PlataformaEstudos.conversa;

import com.estudos.PlataformaEstudos.database.model.conversa.Conversa;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.conversa.ConversaRepository;
import com.estudos.PlataformaEstudos.database.repository.conversa.MensagemChatRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.conversa.ConversaRequestDto;
import com.estudos.PlataformaEstudos.dto.conversa.ConversaResponseDto;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.conversa.ConversaMapper;
import com.estudos.PlataformaEstudos.service.conversa.ConversaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversaServiceTest {

    @InjectMocks
    private ConversaService conversaService;
    @Mock
    private UsuarioRepository userRepository;
    @Mock
    private ConversaRepository conversaRepository;
    @Mock
    private ConversaMapper conversaMapper;
    @Mock
    private MensagemChatRepository mensagemChatRepository;

    @Test
    void criarConversaParaUsuarioAutenticado() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Conversa conversaSalva = new Conversa();
        conversaSalva.setId(2L);
        ConversaResponseDto resposta = ConversaResponseDto.builder().id(2L).build();

        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(conversaRepository.save(any(Conversa.class))).thenReturn(conversaSalva);
        when(conversaMapper.toDto(conversaSalva)).thenReturn(resposta);

        ConversaResponseDto resultado = conversaService.criarConversa("teste@email.com");

        assertEquals(resposta, resultado);
        verify(conversaRepository).save(argThat(conversa ->
                conversa.getUsuario() == usuario));
    }

    @Test
    void criarConversaUsuarioInexistente() {
        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> conversaService.criarConversa("teste@email.com"));
        verify(conversaRepository, never()).save(any());
    }

    @Test
    void renomearConversaPropria() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Conversa conversa = new Conversa();
        conversa.setId(2L);
        ConversaRequestDto pedido = ConversaRequestDto.builder()
                .titulo("  Nova conversa  ")
                .build();
        Conversa conversaAtualizada = new Conversa();
        ConversaResponseDto resposta = ConversaResponseDto.builder()
                .id(2L)
                .titulo("Nova conversa")
                .build();

        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(conversaRepository.findByIdAndUsuarioId(2L, 1L))
                .thenReturn(Optional.of(conversa));
        when(conversaRepository.save(conversa)).thenReturn(conversaAtualizada);
        when(conversaMapper.toDto(conversaAtualizada)).thenReturn(resposta);

        ConversaResponseDto resultado =
                conversaService.renomearConversa(2L, pedido, "teste@email.com");

        assertEquals("Nova conversa", conversa.getTitulo());
        assertEquals(resposta, resultado);
    }

    @Test
    void excluirConversaPropriaRemoveMensagens() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Conversa conversa = new Conversa();
        conversa.setId(2L);
        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(conversaRepository.findByIdAndUsuarioId(2L, 1L))
                .thenReturn(Optional.of(conversa));

        conversaService.excluirConversa(2L, "teste@email.com");

        verify(mensagemChatRepository).deleteByConversaId(2L);
        verify(conversaRepository).delete(conversa);
    }

    @Test
    void excluirConversaDeOutroUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));
        when(conversaRepository.findByIdAndUsuarioId(2L, 1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> conversaService.excluirConversa(2L, "teste@email.com"));
        verify(mensagemChatRepository, never()).deleteByConversaId(any());
        verify(conversaRepository, never()).delete(any());
    }
}
