package br.com.agrosafe.backend.aplicacao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface AplicacaoRepository extends JpaRepository<Aplicacao, Long>{
    // RF01: talhão com aplicações (inclusive canceladas) não pode ser excluído.
    boolean existsByTalhaoId(Long talhaoId);

    //RF01: defensivo com aplicações (inclusive canceladas) não pode ser excluído.
    boolean existsByDefensivoId(Long defensivoId);

    // US-21: maior data de liberação entre as aplicações ativas.
    @Query("""
            SELECT MAX(a.dataLiberacaoCalculada)
            FROM Aplicacao a
            WHERE a.talhao.id = :talhaoId
              AND a.cancelada = false
            """)
    LocalDate buscarMaiorDataLiberacaoAtiva(
            @Param("talhaoId") Long talhaoId
    );

    // US-23: histórico do talhão (inclusive canceladas), da mais recente para a mais antiga.
    // US-25: já traz o autor do registro e quem cancelou, para a auditoria.
    @Query("""
            SELECT a
            FROM Aplicacao a
            JOIN FETCH a.defensivo
            JOIN FETCH a.usuario
            LEFT JOIN FETCH a.canceladaPor
            WHERE a.talhao.id = :talhaoId
            ORDER BY a.dataAplicacao DESC, a.id DESC
            """)
    List<Aplicacao> buscarHistoricoPorTalhao(@Param("talhaoId") Long talhaoId);

    // US-34: aplicações do talhão com data até a data da colheita (inclusive),
    // canceladas ou não, da mais antiga para a mais recente.
    @Query("""
            SELECT a
            FROM Aplicacao a
            JOIN FETCH a.defensivo
            WHERE a.talhao.id = :talhaoId
              AND a.dataAplicacao <= :dataColheita
            ORDER BY a.dataAplicacao ASC, a.id ASC
            """)
    List<Aplicacao> buscarAteDataColheita(
            @Param("talhaoId") Long talhaoId,
            @Param("dataColheita") LocalDate dataColheita
    );
}
