package br.com.agrosafe.backend.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.colheita.ColheitaService;
import br.com.agrosafe.backend.colheita.dto.ColheitaRequest;
import br.com.agrosafe.backend.lote.Lote;
import br.com.agrosafe.backend.lote.LoteRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;

/**
 * US-33, cenário "Falha ao gerar o lote": a colheita e o lote não são gravados.
 *
 * Não usar @Transactional na classe de teste: a transação é do service.
 */
@SpringBootTest
class LoteRollbackTest {

    private static final String EMAIL_OPERADOR = "operador@agrosafe.com";

    @Autowired
    private ColheitaService colheitaService;

    @Autowired
    private ColheitaRepository colheitaRepository;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @MockitoSpyBean
    private LoteRepository loteRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Clock clock;

    private Long talhaoId;

    @BeforeEach
    void setUp() {
        String codigo = "LR-" + UUID.randomUUID().toString().substring(0, 8);

        talhaoId = talhaoRepository.saveAndFlush(
                new Talhao(codigo, new BigDecimal("12.00"), "Soja")
        ).getId();
    }

    @AfterEach
    void limpar() {
        jdbcTemplate.update("DELETE FROM lotes WHERE talhao_id = ?", talhaoId);
        jdbcTemplate.update("DELETE FROM colheitas WHERE talhao_id = ?", talhaoId);
        jdbcTemplate.update("DELETE FROM talhoes WHERE id = ?", talhaoId);
    }

    private ColheitaRequest request() {
        return new ColheitaRequest(
                talhaoId,
                LocalDate.now(clock),
                new BigDecimal("500")
        );
    }

    @Test
    @DisplayName("Falha ao gerar o lote desfaz a colheita")
    void falhaAoGerarLoteDesfazColheita() {

        doThrow(new IllegalStateException("falha simulada ao gerar o lote"))
                .when(loteRepository).save(any(Lote.class));

        assertThatThrownBy(() ->
                colheitaService.registrar(request(), EMAIL_OPERADOR)
        ).isInstanceOf(IllegalStateException.class);

        // Nada ficou gravado para este talhão.
        assertThat(colheitaRepository.findByTalhaoId(talhaoId)).isEmpty();
        assertThat(contar("lotes")).isZero();
        assertThat(contar("colheitas")).isZero();
    }

    // Controle positivo: sem a falha forçada, a mesma operação grava os dois.
    @Test
    @DisplayName("Sem falha, colheita e lote são gravados juntos")
    void semFalhaGravaColheitaELote() {

        colheitaService.registrar(request(), EMAIL_OPERADOR);

        assertThat(contar("colheitas")).isEqualTo(1L);
        assertThat(contar("lotes")).isEqualTo(1L);
    }

    private Long contar(String tabela) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM " + tabela + " WHERE talhao_id = ?",
                Long.class,
                talhaoId
        );
    }
}