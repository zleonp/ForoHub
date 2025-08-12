package com.alura.forohub.modelo;

import com.alura.forohub.modelo.Topico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TopicoRepository extends JpaRepository<Topico, Long> {

    boolean existsByTituloAndMensaje(String titulo, String mensaje);

    Page<Topico> findAllByCursoContainingIgnoreCase(String curso, Pageable pageable);

    Page<Topico> findAll(Pageable pageable);

    @Query("SELECT t FROM Topico t WHERE YEAR(t.fechaCreacion) = :anio")
    Page<Topico> buscarPorAnio(@Param("anio") int anio, Pageable pageable);
}
