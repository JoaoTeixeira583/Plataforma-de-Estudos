package com.estudos.PlataformaEstudos.database.repository.usuario;

import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // se existe esse email
    boolean existsByEmail(String email);
}
