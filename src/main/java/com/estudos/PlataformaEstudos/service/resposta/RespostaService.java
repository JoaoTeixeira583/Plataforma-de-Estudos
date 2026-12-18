package com.estudos.PlataformaEstudos.service.resposta;


import com.estudos.PlataformaEstudos.database.repository.pergunta.PerguntaRepository;
import com.estudos.PlataformaEstudos.database.repository.respostas.RespostaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RespostaService {

    private final RespostaRepository respostaRepository;
    private final PerguntaRepository perguntaRepository;
    private final UsuarioRepository usuarioRepository;
}
