package br.com.agrosafe.backend.colheita;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColheitaRepository extends JpaRepository<Colheita, Long> {

    // US-23: registros do talhão (inclusive cancelados); a ordenação é feita no serviço.
    // US-25: já traz o autor do registro e quem cancelou, para a auditoria.
    @EntityGraph(attributePaths = {"usuario", "canceladaPor"})
    List<Colheita> findByTalhaoId(Long talhaoId);

    // RD-04 e RD-06: proteção do histórico.
    boolean existsByTalhaoId(Long talhaoId);
}