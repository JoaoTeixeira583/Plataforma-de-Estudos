package com.estudos.PlataformaEstudos.categoria;



import com.estudos.PlataformaEstudos.database.model.categoria.Categoria;
import com.estudos.PlataformaEstudos.database.repository.categoria.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
public class CategoriaControllerSecurityTest {

    // permitir simular as requisições
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Test
    public void cadastrarCategoriaSemTokenDeveRetornar401() throws Exception {
        String json = """
            {
                "nome": "Tecnologia",
                "descricao": "Categoria de tecnologia"
            }
            """;

        // simula uma requisição HTTP
        mockMvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized());
    }


    @Test
    public void cadastrarCategoriaComoUsuarioDeveRetornar403() throws Exception {
        String json = """
            {
                "nome": "Tecnologia",
                "descricao": "Categoria de tecnologia"
            }
            """;

        // simula uma requisição HTTP com autenticação de usuário comum
        mockMvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user("usuario").roles("USUARIO")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    public void cadastrarCategoriaComoAdminDeveRetornar201() throws Exception {
        String json = """
            {
                "nome": "Tecnologia",
                "descricao": "Categoria de tecnologia"
            }
            """;

        // simula uma requisição HTTP com autenticação de administrador
        mockMvc.perform(post("/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isCreated());
    }

    @Test
    public void  atualizarCategoriaComoUsuarioDeveRetornar403()throws Exception {

        String json = """
            {
                "nome": "Tecnologia Atualizada",
                "descricao": "Categoria de tecnologia atualizada"
            }
            """;

        // simula uma requisição HTTP com autenticação de usuário comum
        mockMvc.perform(put("/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user("usuario").roles("USUARIO")))
                .andExpect(status().isForbidden());
    }

    @Test
    public void deletarCategoriaComoUsuarioDeveRetornar403() throws Exception {
        mockMvc.perform(delete("/categorias/1")
                        .with(user("usuario").roles("USUARIO")))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    public void deletarCategoriaComoAdminDeveRetornar204() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria para deletar");

        Categoria categoriaSalva = categoriaRepository.save(categoria);
        Long categoriaId = categoriaSalva.getId();

        mockMvc.perform(delete("/categorias/{categoriaId}", categoriaId)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());

        assertFalse(categoriaRepository.existsById(categoriaId));
    }

    @Test
    @Transactional
    public void atualizarCategoriaComoAdminDeveRetornar200() throws Exception {
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria para atualizar");
        categoria.setDescricao("Descrição da categoria para atualizar");

        Categoria categoriaSalva = categoriaRepository.save(categoria);
        Long categoriaId = categoriaSalva.getId();

        String json = """
            {
                "nome": "Categoria Atualizada",
                "descricao": "Descrição atualizada"
            }
            """;

        mockMvc.perform(put("/categorias/{categoriaId}", categoriaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());

        Optional<Categoria> categoriaAtualizada = categoriaRepository.findById(categoriaId);

        // verifica se foi encontrado no banco
        assertTrue(categoriaAtualizada.isPresent());

        // compara os valores atualizados com os esperados
        assertEquals("Categoria Atualizada", categoriaAtualizada.get().getNome());
        assertEquals("Descrição atualizada", categoriaAtualizada.get().getDescricao());
    }
}
