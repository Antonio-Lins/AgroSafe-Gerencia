package br.com.agrosafe.backend.colheita;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColheitaRepository extends JpaRepository<Colheita, Long> {

    // US-23: registros do talhão (inclusive cancelados); a ordenação é feita no serviço.
    List<Colheita> findByTalhaoId(Long talhaoId);

    // RD-04 e RD-06: proteção do histórico.
    boolean existsByTalhaoId(Long talhaoId);
}