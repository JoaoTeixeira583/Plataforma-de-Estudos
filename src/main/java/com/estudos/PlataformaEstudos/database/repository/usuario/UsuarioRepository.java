package com.estudos.PlataformaEstudos.database.repository.usuario;

import com.estudos.PlataformaEstudos.database.model.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // se existe esse email
    boolean existsByEmail(String email);

    Optional<Usuario> findByEmail(String email);
}
