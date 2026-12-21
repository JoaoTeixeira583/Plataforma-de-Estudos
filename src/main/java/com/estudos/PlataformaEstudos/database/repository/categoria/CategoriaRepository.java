package com.estudos.PlataformaEstudos.database.repository.categoria;

import com.estudos.PlataformaEstudos.database.model.categoria.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long>{

    // para verificar se existe uma categoria com o mesmo nome, ignorando maiúsculas e minúsculas
    boolean existsByNomeIgnoreCase(String nome);

}
