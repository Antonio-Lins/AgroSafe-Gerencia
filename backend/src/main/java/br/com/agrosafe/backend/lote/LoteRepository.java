package br.com.agrosafe.backend.lote;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoteRepository extends JpaRepository<Lote, Long> {

    boolean existsByCodigo(String codigo);

    // US-34: consulta de lote já trazendo a colheita e o talhão.
    @EntityGraph(attributePaths = {"colheita", "talhao"})
    Optional<Lote> findByCodigo(String codigo);
}
