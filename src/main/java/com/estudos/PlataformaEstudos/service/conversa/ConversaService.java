package com.estudos.PlataformaEstudos.service.conversa;

import com.estudos.PlataformaEstudos.database.model.conversa.Conversa;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.conversa.ConversaRepository;
import com.estudos.PlataformaEstudos.database.repository.conversa.MensagemChatRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.conversa.ConversaRequestDto;
import com.estudos.PlataformaEstudos.dto.conversa.ConversaResponseDto;
import com.estudos.PlataformaEstudos.exception.comum.RecursoNaoEncontradoException;
import com.estudos.PlataformaEstudos.mapper.conversa.ConversaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConversaService {

    private final UsuarioRepository userRepository;
    private final ConversaRepository conversaRepository;
    private final ConversaMapper conversaMapper;
    private final MensagemChatRepository mensagemChatRepository;

    public ConversaResponseDto criarConversa(String email){
        Usuario usuario = userRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Conversa conversa = new Conversa();
        // associar a convers com o usuario
        conversa.setUsuario(usuario);

        Conversa conversaSalva = conversaRepository.save(conversa);

        return conversaMapper.toDto(conversaSalva);
    }

    public List<ConversaResponseDto> listarMinhasConversas(String email) {
        Usuario usuario = userRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        List<Conversa> conversas = conversaRepository.findByUsuarioIdOrderByAtualizadaEmDesc(usuario.getId());

        List<ConversaResponseDto> conversasDto = conversas.stream()
                .map(conversaMapper::toDto)
                .toList();

        return conversasDto;
    }

    public ConversaResponseDto renomearConversa(Long conversaId, ConversaRequestDto pedido,String email) {
        Usuario usuario = userRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Conversa conversa = conversaRepository.findByIdAndUsuarioId(conversaId,usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conversa não encontrada"));

        // strip serve para remover espaços em branco no início e no final da string
        String tituloNormalizado = pedido.getTitulo().strip();

        conversa.setTitulo(tituloNormalizado);
        Conversa conversaAtualizada = conversaRepository.save(conversa);

        return conversaMapper.toDto(conversaAtualizada);
    }

    @Transactional
    public void  excluirConversa(Long conversaId, String email) {
        Usuario usuario = userRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));

        Conversa conversa = conversaRepository.findByIdAndUsuarioId(conversaId,usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conversa não encontrada"));

        mensagemChatRepository.deleteByConversaId(conversa.getId());
        conversaRepository.delete(conversa);
    }
}
