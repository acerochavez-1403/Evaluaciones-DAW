package com.acero.dawi.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.acero.dawi.entity.Libro;

public interface LibroRepository extends JpaRepository<Libro, Integer> {

    boolean existsByIsbn(String isbn);

    Optional<Libro> findByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Integer id);
}
