package br.com.agrosafe.backend.lote;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoteRepository extends JpaRepository<Lote, Long> {

    boolean existsByCodigo(String codigo);

    // Usado pela US-34 (consulta de lote).
    Optional<Lote> findByCodigo(String codigo);
}
