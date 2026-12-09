package br.com.agrosafe.backend.lote;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoteRepository extends JpaRepository<Lote, Long> {

    boolean existsByCodigo(String codigo);

    // US-34: consulta de lote já trazendo a colheita e o talhão.
    @EntityGraph(attributePaths = {"colheita", "talhao"})
    Optional<Lote> findByCodigo(String codigo);

    // US-35: lista os lotes do talhão com período opcional e inclusivo.
    @Query("""
            SELECT l FROM Lote l
            JOIN FETCH l.colheita c
            JOIN FETCH l.talhao t
            WHERE t.id = :talhaoId
              AND c.dataColheita >= :dataInicial
              AND c.dataColheita <= :dataFinal
            ORDER BY c.dataColheita DESC, l.id DESC
            """)
    List<Lote> buscarPorTalhaoEPeriodo(
            @Param("talhaoId") Long talhaoId,
            @Param("dataInicial") LocalDate dataInicial,
            @Param("dataFinal") LocalDate dataFinal
    );
}
