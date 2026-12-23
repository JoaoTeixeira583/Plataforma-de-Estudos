package com.estudos.PlataformaEstudos.security;

import com.estudos.PlataformaEstudos.database.model.anotacao.Anotacao;
import com.estudos.PlataformaEstudos.database.model.materia.Materia;
import com.estudos.PlataformaEstudos.database.model.pergunta.Pergunta;
import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import com.estudos.PlataformaEstudos.database.repository.anotacao.AnotacaoRepository;
import com.estudos.PlataformaEstudos.database.repository.materia.MateriaRepository;
import com.estudos.PlataformaEstudos.database.repository.pergunta.PerguntaRepository;
import com.estudos.PlataformaEstudos.database.repository.respostas.RespostaRepository;
import com.estudos.PlataformaEstudos.database.repository.usuario.UsuarioRepository;
import com.estudos.PlataformaEstudos.dto.resposta.CorrecaoRespostaDto;
import com.estudos.PlataformaEstudos.enums.perfil.Perfil;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaNivel;
import com.estudos.PlataformaEstudos.enums.pergunta.PerguntaTipo;
import com.estudos.PlataformaEstudos.service.resposta.CorrecaoRespostaIaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AcessoUsuarioSecurityTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private MateriaRepository materiaRepository;
    @Autowired
    private AnotacaoRepository anotacaoRepository;
    @Autowired
    private PerguntaRepository perguntaRepository;
    @Autowired
    private RespostaRepository respostaRepository;
    // substitui para um componente real por um mock, para que possamos controlar o comportamento do serviço durante os testes
    @MockitoBean
    private CorrecaoRespostaIaService correcaoRespostaIaService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    public void renomearMateriaDeOutroUsuarioDeveRetornar404() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuário de teste");
        usuario.setEmail("teste-" + java.util.UUID.randomUUID() + "@email.com");
        usuario.setPerfil(Perfil.USUARIO);
        usuario.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Usuario usuario2 = new Usuario();
        usuario2.setNome("Outro usuário");
        usuario2.setEmail("teste2-" + java.util.UUID.randomUUID() + "@email.com");
        usuario2.setPerfil(Perfil.USUARIO);
        usuario2.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo2 = usuarioRepository.save(usuario2);

        Materia materia = new Materia();
        materia.setNome("Matéria do usuário 1");
        materia.setUsuario(usuarioSalvo);
        Materia materiaSalva = materiaRepository.save(materia);

        mockMvc.perform(patch("/materias/{materiaId}/nome", materiaSalva.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ \"nome\": \"Novo nome da matéria\" }")
                                .with(user(usuarioSalvo2.getEmail()).roles("USUARIO"))
                )
                .andExpect(status().isNotFound());

        Optional<Materia> materiaBusca = materiaRepository.findById(materiaSalva.getId());

        assertTrue(materiaBusca.isPresent());
        assertEquals("Matéria do usuário 1", materiaBusca.get().getNome());
    }

    @Test
    @Transactional
    public void renomearPropriaMateriaDeveRetornar200() throws Exception{

        Usuario usuario = new Usuario();
        usuario.setNome("Usuário de teste");
        usuario.setEmail("teste-" + java.util.UUID.randomUUID() + "@email.com");
        usuario.setPerfil(Perfil.USUARIO);
        usuario.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Materia materia = new Materia();
        materia.setNome("Matéria do usuário 1");
        materia.setUsuario(usuarioSalvo);
        Materia materiaSalva = materiaRepository.save(materia);

        mockMvc.perform(patch("/materias/{materiaId}/nome", materiaSalva.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ \"nome\": \"Novo nome da matéria\" }")
                                .with(user(usuarioSalvo.getEmail()).roles("USUARIO"))
                )
                .andExpect(status().isOk());

        Optional<Materia> materiaBusca = materiaRepository.findById(materiaSalva.getId());

        assertTrue(materiaBusca.isPresent());
        assertEquals("novo nome da matéria", materiaBusca.get().getNome());
    }

    @Test
    @Transactional
    public void criarAnotacaoEmMateriaDeOutroUsuarioDeveRetornar404() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuário de teste");
        usuario.setEmail("teste-" + java.util.UUID.randomUUID() + "@email.com");
        usuario.setPerfil(Perfil.USUARIO);
        usuario.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Usuario usuario1 = new Usuario();
        usuario1.setNome("Outro usuário");
        usuario1.setEmail("teste2-" + java.util.UUID.randomUUID() + "@email.com");
        usuario1.setPerfil(Perfil.USUARIO);
        usuario1.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo1 = usuarioRepository.save(usuario1);

        Materia materia = new Materia();
        materia.setNome("Matéria do usuário 1");
        materia.setUsuario(usuarioSalvo);
        Materia materiaSalva = materiaRepository.save(materia);

        String json = """
        {
            "titulo": "Anotação de teste",
            "conteudo": "Conteúdo da anotação de teste",
            "materiaId": %d
        }
        """.formatted(materiaSalva.getId());

        mockMvc.perform(post("/anotacoes")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .with(user(usuarioSalvo1.getEmail()).roles("USUARIO"))
                )
                .andExpect(status().isNotFound());

        assertFalse(anotacaoRepository.existsByMateriaId(materiaSalva.getId()));
    }

    @Test
    @Transactional
    public void  criarAnotacaoNaPropriaMateriaDeveRetornar201() throws Exception {

        Usuario usuario = new Usuario();
        usuario.setNome("Usuário de teste");
        usuario.setEmail("teste-" + java.util.UUID.randomUUID() + "@email.com");
        usuario.setPerfil(Perfil.USUARIO);
        usuario.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Materia materia = new Materia();
        materia.setNome("Matéria do usuário 1");
        materia.setUsuario(usuarioSalvo);
        Materia materiaSalva = materiaRepository.save(materia);

        String json = """
        {
            "titulo": "Anotação de teste",
            "conteudo": "Conteúdo da anotação de teste",
            "materiaId": %d
        }
        """.formatted(materiaSalva.getId());

        mockMvc.perform(post("/anotacoes")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .with(user(usuarioSalvo.getEmail()).roles("USUARIO"))
                )
                .andExpect(status().isCreated());

        assertTrue(anotacaoRepository.existsByMateriaId(materiaSalva.getId()));
    }

    @Test
    @Transactional
    public void responderPerguntaDeOutroUsuarioDeveRetornar404() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuário de teste");
        usuario.setEmail("teste-" + java.util.UUID.randomUUID() + "@email.com");
        usuario.setPerfil(Perfil.USUARIO);
        usuario.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Usuario usuario1 = new Usuario();
        usuario1.setNome("Outro usuário");
        usuario1.setEmail("teste2-" + java.util.UUID.randomUUID() + "@email.com");
        usuario1.setPerfil(Perfil.USUARIO);
        usuario1.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo1 = usuarioRepository.save(usuario1);

        Materia materia = new Materia();
        materia.setNome("Matéria do usuário 1");
        materia.setUsuario(usuarioSalvo);
        Materia materiaSalva = materiaRepository.save(materia);

        Anotacao anotacao = new Anotacao();
        anotacao.setTitulo("Anotação de teste");
        anotacao.setConteudo("Conteúdo da anotação de teste");
        anotacao.setMateria(materiaSalva);
        Anotacao anotacaoSalva = anotacaoRepository.save(anotacao);

        Pergunta pergunta = new Pergunta();
        pergunta.setEnunciado("Pergunta de teste");
        pergunta.setNivel(PerguntaNivel.FACIL);
        pergunta.setTipo(PerguntaTipo.ABERTA);
        pergunta.setRespostaEsperada("Resposta esperada de teste");
        pergunta.setAnotacao(anotacaoSalva);
        Pergunta perguntaSalva = perguntaRepository.save(pergunta);

        String json = """
        {
            "perguntaId": %d,
            "conteudo": "Resposta de teste"
        }
        """.formatted(perguntaSalva.getId());

        mockMvc.perform(post("/respostas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .with(user(usuarioSalvo1.getEmail()).roles("USUARIO"))
                )
                .andExpect(status().isNotFound());

        assertFalse(respostaRepository.existsByPerguntaId(perguntaSalva.getId()));
    }

    @Test
    @Transactional
    public void responderPropriaPerguntaDeveRetornar201() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuário de teste");
        usuario.setEmail("teste-" + java.util.UUID.randomUUID() + "@email.com");
        usuario.setPerfil(Perfil.USUARIO);
        usuario.setSenha(passwordEncoder.encode("senha"));
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Materia materia = new Materia();
        materia.setNome("Matéria do usuário 1");
        materia.setUsuario(usuarioSalvo);
        Materia materiaSalva = materiaRepository.save(materia);

        Anotacao anotacao = new Anotacao();
        anotacao.setTitulo("Anotação de teste");
        anotacao.setConteudo("Conteúdo da anotação de teste");
        anotacao.setMateria(materiaSalva);
        Anotacao anotacaoSalva = anotacaoRepository.save(anotacao);

        Pergunta pergunta = new Pergunta();
        pergunta.setEnunciado("Pergunta de teste");
        pergunta.setNivel(PerguntaNivel.FACIL);
        pergunta.setTipo(PerguntaTipo.ABERTA);
        pergunta.setRespostaEsperada("Resposta esperada de teste");
        pergunta.setAnotacao(anotacaoSalva);
        Pergunta perguntaSalva = perguntaRepository.save(pergunta);

        // cria um versão simulada do dto
        CorrecaoRespostaDto correcao = mock(CorrecaoRespostaDto.class);

        when(correcao.getNota())
                .thenReturn(85);
        when(correcao.getFeedback())
                .thenReturn("Resposta Correta");

        // anyString aceita qualqeur string no argumento
        when(correcaoRespostaIaService.corrigirResposta(
                anyString(), anyString(), anyString()
        )).thenReturn(correcao);

        String json = """
        {
            "perguntaId": %d,
            "conteudo": "Resposta de teste"
        }
        """.formatted(perguntaSalva.getId());

        mockMvc.perform(post("/respostas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                                .with(user(usuarioSalvo.getEmail()).roles("USUARIO"))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nota").value(85))
                .andExpect(jsonPath("$.feedbackIa").value("Resposta Correta"));

        assertTrue(respostaRepository.existsByPerguntaId(perguntaSalva.getId()));
    }
}