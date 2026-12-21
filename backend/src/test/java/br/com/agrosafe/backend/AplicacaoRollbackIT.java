package br.com.agrosafe.backend;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.aplicacao.AplicacaoService;
import br.com.agrosafe.backend.aplicacao.dto.AplicacaoRequest;
import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.defensivo.DefensivoRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;

/**
 * RD-02 / D3 - Consistência transacional.
 *
 * Verifica o rollback real no PostgreSQL quando ocorre
 * uma falha durante a atualização da liberação do talhão.
 *
 * Não utilizar @Transactional na classe de teste:
 * as transações devem ser controladas pelo service.
 */
@SpringBootTest
@ActiveProfiles("migrationtest")
class AplicacaoRollbackIT {

    private static final String EMAIL_OPERADOR =
            "operador@agrosafe.com";

    private static final String EMAIL_GESTOR =
            "gestor@agrosafe.com";

    @Autowired
    private AplicacaoService aplicacaoService;

    @Autowired
    private AplicacaoRepository aplicacaoRepository;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @Autowired
    private DefensivoRepository defensivoRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Clock clock;

    private Long talhaoId;
    private Long defensivoAId;
    private Long defensivoBId;

    private String nomeRestricao;
    private LocalDate dataAplicacao;
    private LocalDate liberacaoA;
    private LocalDate liberacaoB;

    @BeforeEach
    void setUp() {

        // Proteção para não executar alterações de schema
        // acidentalmente em outro banco.
        String banco = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        assertThat(banco)
                .isEqualTo("agrosafe_migration_test");

        String identificador = UUID.randomUUID()
                .toString()
                .replace("-", "");

        nomeRestricao = "ck_rd02_" + identificador;

        dataAplicacao = LocalDate.now(clock).minusDays(5);

        liberacaoA = dataAplicacao.plusDays(10);
        liberacaoB = dataAplicacao.plusDays(20);

        Talhao talhao = talhaoRepository.saveAndFlush(
                new Talhao(
                        "RD02-" + identificador,
                        new BigDecimal("12.00"),
                        "Soja"
                )
        );

        talhaoId = talhao.getId();

        Defensivo defensivoA =
                defensivoRepository.saveAndFlush(
                        new Defensivo(
                                "Produto A - " + identificador,
                                "Principio A",
                                10
                        )
                );

        defensivoAId = defensivoA.getId();

        Defensivo defensivoB =
                defensivoRepository.saveAndFlush(
                        new Defensivo(
                                "Produto B - " + identificador,
                                "Principio B",
                                20
                        )
                );

        defensivoBId = defensivoB.getId();
    }

    // ---------------------------------------------------------
    // RD02-01: Rollback durante o registro de aplicação
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD02-01: Falha no registro desfaz a aplicação")
    void falhaAoAtualizarTalhaoDesfazRegistro() {

        // Registra uma primeira aplicação normalmente.
        Long aplicacaoAId = registrarAplicacao(defensivoAId);

        assertThat(consultarLiberacao())
                .isEqualTo(liberacaoA);

        assertThat(quantidadeAplicacoes())
                .isEqualTo(1L);

        // Impede alterações na data de liberação.
        bloquearAlteracaoLiberacao(liberacaoA);

        // A segunda aplicação deveria aumentar a liberação.
        // A atualização do talhão provocará uma falha real.
        Throwable erro = catchThrowable(() ->
                registrarAplicacao(defensivoBId)
        );

        verificarViolacaoRestricao(erro);

        // O talhão deve manter a liberação anterior.
        assertThat(consultarLiberacao())
                .isEqualTo(liberacaoA);

        // A segunda aplicação não pode permanecer no banco.
        assertThat(quantidadeAplicacoes())
                .isEqualTo(1L);

        assertThat(aplicacaoRepository.existsById(aplicacaoAId))
                .isTrue();

        Long quantidadeProdutoB = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM aplicacoes
                WHERE talhao_id = ?
                  AND defensivo_id = ?
                """,
                Long.class,
                talhaoId,
                defensivoBId
        );

        assertThat(quantidadeProdutoB)
                .isZero();

        // Controle positivo: sem a falha forçada,
        // a mesma operação deve funcionar.
        removerRestricao();

        registrarAplicacao(defensivoBId);

        assertThat(quantidadeAplicacoes())
                .isEqualTo(2L);

        assertThat(consultarLiberacao())
                .isEqualTo(liberacaoB);
    }

// ---------------------------------------------------------
// RD02-03: Rollback no registro da primeira aplicação
// ---------------------------------------------------------

@Test
@DisplayName("RD02-03: Falha na primeira aplicação preserva talhão sem liberação")
void falhaNaPrimeiraAplicacaoPreservaTalhaoSemLiberacao() {

    // Estado inicial: talhão sem aplicações.
    assertThat(consultarLiberacao())
            .isNull();

    assertThat(quantidadeAplicacoes())
            .isZero();

    // Impede que a data de liberação deixe de ser nula.
    bloquearAlteracaoLiberacao(null);

    // A primeira aplicação deveria definir a liberação.
    Throwable erro = catchThrowable(() ->
            registrarAplicacao(defensivoAId)
    );

    verificarViolacaoRestricao(erro);

    // Nenhuma aplicação deve permanecer no banco.
    assertThat(quantidadeAplicacoes())
            .isZero();

    // O talhão deve preservar seu estado inicial.
    assertThat(consultarLiberacao())
            .isNull();

    // Confirma a consistência com as aplicações ativas.
    assertThat(aplicacaoRepository
            .buscarMaiorDataLiberacaoAtiva(talhaoId))
            .isNull();

    // Controle positivo: a operação deve funcionar
    // normalmente após remover a restrição.
    removerRestricao();

    Long aplicacaoId = registrarAplicacao(defensivoAId);

    assertThat(aplicacaoRepository.existsById(aplicacaoId))
            .isTrue();

    assertThat(quantidadeAplicacoes())
            .isEqualTo(1L);

    assertThat(consultarLiberacao())
            .isEqualTo(liberacaoA);

    assertThat(aplicacaoRepository
            .buscarMaiorDataLiberacaoAtiva(talhaoId))
            .isEqualTo(liberacaoA);
}

    // ---------------------------------------------------------
    // RD02-02: Rollback durante o cancelamento
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD02-02: Falha no recálculo desfaz cancelamento")
    void falhaAoRecalcularTalhaoDesfazCancelamento() {

        Long aplicacaoAId = registrarAplicacao(defensivoAId);
        Long aplicacaoBId = registrarAplicacao(defensivoBId);

        assertThat(consultarLiberacao())
                .isEqualTo(liberacaoB);

        assertThat(quantidadeAplicacoes())
                .isEqualTo(2L);

        // Impede que o cancelamento reduza a liberação.
        bloquearAlteracaoLiberacao(liberacaoB);

        Throwable erro = catchThrowable(() ->
                aplicacaoService.cancelar(
                        aplicacaoBId,
                        "Cancelamento para teste de rollback",
                        EMAIL_GESTOR
                )
        );

        verificarViolacaoRestricao(erro);

        // O cancelamento e os dados de auditoria devem
        // ter sido desfeitos junto com a transação.
        Aplicacao aplicacaoB = aplicacaoRepository
                .findById(aplicacaoBId)
                .orElseThrow();

        assertThat(aplicacaoB.isCancelada())
                .isFalse();

        assertThat(aplicacaoB.getMotivoCancelamento())
                .isNull();

        assertThat(aplicacaoB.getCanceladaPor())
                .isNull();

        assertThat(aplicacaoB.getCanceladaEm())
                .isNull();

        assertThat(aplicacaoB.getDataLiberacaoCalculada())
                .isEqualTo(liberacaoB);

        Aplicacao aplicacaoA = aplicacaoRepository
                .findById(aplicacaoAId)
                .orElseThrow();

        assertThat(aplicacaoA.isCancelada())
                .isFalse();

        assertThat(quantidadeAplicacoes())
                .isEqualTo(2L);

        // A data do talhão também permanece inalterada.
        assertThat(consultarLiberacao())
                .isEqualTo(liberacaoB);

        // Controle positivo: confirma que o cancelamento
        // funciona normalmente sem a restrição.
        removerRestricao();

        aplicacaoService.cancelar(
                aplicacaoBId,
                "Cancelamento para teste de rollback",
                EMAIL_GESTOR
        );

        Aplicacao depois = aplicacaoRepository
                .findById(aplicacaoBId)
                .orElseThrow();

        assertThat(depois.isCancelada())
                .isTrue();

        assertThat(consultarLiberacao())
                .isEqualTo(liberacaoA);
    }

// ---------------------------------------------------------
// RD02-04: Rollback no cancelamento da última aplicação
// ---------------------------------------------------------

@Test
@DisplayName("RD02-04: Falha no cancelamento da última aplicação preserva a liberação")
void falhaAoCancelarUltimaAplicacaoPreservaLiberacao() {

    // Registra uma única aplicação no talhão.
    Long aplicacaoId = registrarAplicacao(defensivoAId);

    assertThat(quantidadeAplicacoes())
            .isEqualTo(1L);

    assertThat(consultarLiberacao())
            .isEqualTo(liberacaoA);

    assertThat(aplicacaoRepository
            .buscarMaiorDataLiberacaoAtiva(talhaoId))
            .isEqualTo(liberacaoA);

    // Impede que a data de liberação seja alterada para nulo.
    bloquearAlteracaoLiberacao(liberacaoA);

    String motivo = "Cancelamento da ultima aplicacao para teste D3";

    // O cancelamento deve provocar uma falha real no PostgreSQL.
    Throwable erro = catchThrowable(() ->
            aplicacaoService.cancelar(
                    aplicacaoId,
                    motivo,
                    EMAIL_GESTOR
            )
    );

    verificarViolacaoRestricao(erro);

    // Consulta novamente a aplicação após o rollback.
    Aplicacao aplicacao = aplicacaoRepository
            .findById(aplicacaoId)
            .orElseThrow();

    // A aplicação deve permanecer ativa.
    assertThat(aplicacao.isCancelada())
            .isFalse();

    // Os dados de auditoria não devem ser persistidos.
    assertThat(aplicacao.getMotivoCancelamento())
            .isNull();

    assertThat(aplicacao.getCanceladaPor())
            .isNull();

    assertThat(aplicacao.getCanceladaEm())
            .isNull();

    // A data original da aplicação deve ser preservada.
    assertThat(aplicacao.getDataLiberacaoCalculada())
            .isEqualTo(liberacaoA);

    assertThat(quantidadeAplicacoes())
            .isEqualTo(1L);

    // O talhão deve manter sua data de liberação.
    assertThat(consultarLiberacao())
            .isEqualTo(liberacaoA);

    assertThat(aplicacaoRepository
            .buscarMaiorDataLiberacaoAtiva(talhaoId))
            .isEqualTo(liberacaoA);

    // Controle positivo: remove a falha forçada.
    removerRestricao();

    aplicacaoService.cancelar(
            aplicacaoId,
            motivo,
            EMAIL_GESTOR
    );

    Aplicacao depois = aplicacaoRepository
            .findById(aplicacaoId)
            .orElseThrow();

    // O cancelamento agora deve ser persistido.
    assertThat(depois.isCancelada())
            .isTrue();

    assertThat(depois.getMotivoCancelamento())
            .isEqualTo(motivo);

    assertThat(depois.getCanceladaPor())
            .isNotNull();

    assertThat(depois.getCanceladaEm())
            .isNotNull();

    // O registro original deve permanecer no histórico.
    assertThat(quantidadeAplicacoes())
            .isEqualTo(1L);

    // Sem aplicações ativas, a liberação deve ser nula.
    assertThat(consultarLiberacao())
            .isNull();

    assertThat(aplicacaoRepository
            .buscarMaiorDataLiberacaoAtiva(talhaoId))
            .isNull();
}

    // ---------------------------------------------------------
    // Métodos auxiliares
    // ---------------------------------------------------------

    private Long registrarAplicacao(Long defensivoId) {

        AplicacaoRequest request = new AplicacaoRequest(
                talhaoId,
                defensivoId,
                dataAplicacao
        );

        return aplicacaoService
                .registrar(request, EMAIL_OPERADOR)
                .id();
    }

    private LocalDate consultarLiberacao() {

        return talhaoRepository
                .findById(talhaoId)
                .orElseThrow()
                .getDataLiberacao();
    }

    private Long quantidadeAplicacoes() {

        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM aplicacoes
                WHERE talhao_id = ?
                """,
                Long.class,
                talhaoId
        );
    }

private void bloquearAlteracaoLiberacao(
        LocalDate dataPermitida) {

    // Permite testar tanto datas existentes quanto
    // talhões que ainda não possuem data de liberação.
    String valorPermitido = dataPermitida == null
            ? "NULL"
            : "DATE '" + dataPermitida + "'";

    String sql = """
            ALTER TABLE talhoes
            ADD CONSTRAINT %s
            CHECK (
                id <> %d
                OR data_liberacao IS NOT DISTINCT FROM %s
            )
            """.formatted(
            nomeRestricao,
            talhaoId,
            valorPermitido
    );

    jdbcTemplate.execute(sql);
}

    private void verificarViolacaoRestricao(Throwable erro) {

        assertThat(erro)
                .as("A operação deve falhar")
                .isNotNull();

        Throwable causa = erro;

        while (causa != null) {

            if (causa instanceof SQLException sqlException
                    && "23514".equals(sqlException.getSQLState())
                    && sqlException.getMessage() != null
                    && sqlException.getMessage()
                    .contains(nomeRestricao)) {

                return;
            }

            causa = causa.getCause();
        }

        throw new AssertionError(
                "A operação deveria falhar por violar "
                        + "a restrição criada para o teste.",
                erro
        );
    }

    private void removerRestricao() {

        if (nomeRestricao != null) {

            jdbcTemplate.execute(
                    "ALTER TABLE talhoes DROP CONSTRAINT IF EXISTS "
                            + nomeRestricao
            );
        }
    }

    // ---------------------------------------------------------
    // Limpeza dos dados de teste
    // ---------------------------------------------------------

    @AfterEach
    void limparDados() {

        removerRestricao();

        if (talhaoId != null) {

            jdbcTemplate.update(
                    "DELETE FROM aplicacoes WHERE talhao_id = ?",
                    talhaoId
            );

            talhaoRepository.deleteById(talhaoId);
        }

        if (defensivoAId != null) {
            defensivoRepository.deleteById(defensivoAId);
        }

        if (defensivoBId != null) {
            defensivoRepository.deleteById(defensivoBId);
        }
    }
}
