
package br.com.agrosafe.backend.controller;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.defensivo.DefensivoRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * RD-06 / D6 - Preservação do histórico.
 *
 * Verifica que alterações posteriores na carência dos
 * defensivos não modificam as datas de liberação armazenadas
 * nas aplicações, inclusive durante consultas e recálculos.
 */
@SpringBootTest
@Transactional
@Import(PreservacaoHistoricoIntegracaoTest.ConfigRelogio.class)
@WithMockUser(
        username = "gestor@agrosafe.com",
        roles = "GESTOR"
)
class PreservacaoHistoricoIntegracaoTest {

    private static final LocalDate DATA_A =
            LocalDate.of(2026, 10, 1);

    private static final LocalDate DATA_B =
            LocalDate.of(2026, 10, 5);

    private static final LocalDate LIBERACAO_A =
            LocalDate.of(2026, 10, 11);

    private static final LocalDate LIBERACAO_B =
            LocalDate.of(2026, 10, 20);

    @TestConfiguration
    static class ConfigRelogio {

        @Bean
        @Primary
        Clock clockTesteRD06() {
            return Clock.fixed(
                    Instant.parse("2026-12-05T13:00:00Z"),
                    ZoneId.of("America/Fortaleza")
            );
        }
    }

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AplicacaoRepository aplicacaoRepository;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @Autowired
    private DefensivoRepository defensivoRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;

    private Talhao talhao;
    private Defensivo produtoA;
    private Defensivo produtoB;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        talhao = talhaoRepository.saveAndFlush(
                new Talhao(
                        "RD06-A1",
                        new BigDecimal("12.00"),
                        "Soja"
                )
        );

        produtoA = defensivoRepository.saveAndFlush(
                new Defensivo("Produto A", "Principio A", 10)
        );

        produtoB = defensivoRepository.saveAndFlush(
                new Defensivo("Produto B", "Principio B", 15)
        );
    }

    // ---------------------------------------------------------
    // RD06-01 e RD06-02:
    // Alteração da carência não modifica aplicações antigas.
    // ---------------------------------------------------------

    @ParameterizedTest(name = "Nova carência do produto B: {0}")
    @ValueSource(ints = {30, 5})
    @DisplayName("RD06-01/02: Preservar datas após alterar carência")
    void alterarCarenciaPreservaAplicacoesAntigas(
            int novaCarencia) throws Exception {

        Long idA = registrarAplicacao(
                produtoA, DATA_A, LIBERACAO_A
        );

        Long idB = registrarAplicacao(
                produtoB, DATA_B, LIBERACAO_B
        );

        verificarLiberacaoTalhao(LIBERACAO_B);

        // A alteração é realizada pela API real.
        alterarCarencia(produtoB, novaCarencia);

        entityManager.flush();
        entityManager.clear();

        // Confirma que o cadastro realmente foi alterado.
        Defensivo produtoAtualizado = defensivoRepository
                .findById(produtoB.getId())
                .orElseThrow();

        assertThat(produtoAtualizado.getDiasCarencia())
                .isEqualTo(novaCarencia);

        // As aplicações antigas não podem ser modificadas.
        verificarAplicacao(idA, produtoA, DATA_A,
                LIBERACAO_A, false);

        verificarAplicacao(idB, produtoB, DATA_B,
                LIBERACAO_B, false);

        // A data original do talhão também permanece.
        verificarLiberacaoTalhao(LIBERACAO_B);
    }

    // ---------------------------------------------------------
    // RD06-03:
    // Novas aplicações utilizam a carência atualizada.
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD06-03: Nova aplicação usa a nova carência")
    void novaAplicacaoUtilizaCarenciaAtualizada()
            throws Exception {

        Long idA = registrarAplicacao(
                produtoA, DATA_A, LIBERACAO_A
        );

        alterarCarencia(produtoA, 20);

        LocalDate novaDataAplicacao =
                LocalDate.of(2026, 10, 15);

        LocalDate novaLiberacao =
                LocalDate.of(2026, 11, 4);

        Long idNova = registrarAplicacao(
                produtoA,
                novaDataAplicacao,
                novaLiberacao
        );

        entityManager.flush();
        entityManager.clear();

        // Aplicação antiga mantém 10 dias de carência.
        verificarAplicacao(idA, produtoA, DATA_A,
                LIBERACAO_A, false);

        // Aplicação nova utiliza 20 dias de carência.
        verificarAplicacao(idNova, produtoA,
                novaDataAplicacao, novaLiberacao, false);

        verificarLiberacaoTalhao(novaLiberacao);

        assertThat(aplicacaoRepository
                .buscarHistoricoPorTalhao(talhao.getId()))
                .hasSize(2);
    }

    // ---------------------------------------------------------
    // RD06-04:
    // Recálculo após cancelamento utiliza as datas armazenadas.
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD06-04: Recálculo preserva a carência histórica")
    void cancelarAposAlterarCarenciasPreservaDatasOriginais()
            throws Exception {

        Long idA = registrarAplicacao(
                produtoA, DATA_A, LIBERACAO_A
        );

        Long idB = registrarAplicacao(
                produtoB, DATA_B, LIBERACAO_B
        );

        alterarCarencia(produtoA, 20);
        alterarCarencia(produtoB, 30);

        verificarLiberacaoTalhao(LIBERACAO_B);

        cancelarAplicacao(idB, "Aplicação registrada por engano");

        entityManager.flush();
        entityManager.clear();

        // A aplicação A continua ativa com a data original.
        verificarAplicacao(idA, produtoA, DATA_A,
                LIBERACAO_A, false);

        // A aplicação B continua armazenada, mas cancelada.
        verificarAplicacao(idB, produtoB, DATA_B,
                LIBERACAO_B, true);

        // Deve retornar para 11/10, e não para 21/10.
        verificarLiberacaoTalhao(LIBERACAO_A);

        assertThat(aplicacaoRepository
                .buscarMaiorDataLiberacaoAtiva(talhao.getId()))
                .isEqualTo(LIBERACAO_A);
    }

    // ---------------------------------------------------------
    // RD06-05:
    // Consulta do histórico após alteração cadastral.
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD06-05: API do histórico preserva as datas")
    void consultarHistoricoAposAlterarCarencias()
            throws Exception {

        Long idA = registrarAplicacao(
                produtoA, DATA_A, LIBERACAO_A
        );

        Long idB = registrarAplicacao(
                produtoB, DATA_B, LIBERACAO_B
        );

        alterarCarencia(produtoA, 20);
        alterarCarencia(produtoB, 30);

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(
                        get("/talhoes/{id}/historico",
                                talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))

                // Aplicação B: mais recente.
                .andExpect(jsonPath("$[0].id")
                        .value(idB.intValue()))
                .andExpect(jsonPath("$[0].tipo")
                        .value("APLICACAO"))
                .andExpect(jsonPath("$[0].dataReferencia")
                        .value("2026-10-05"))
                .andExpect(jsonPath("$[0].dataLiberacaoCalculada")
                        .value("2026-10-20"))
                .andExpect(jsonPath("$[0].cancelado")
                        .value(false))

                // Aplicação A.
                .andExpect(jsonPath("$[1].id")
                        .value(idA.intValue()))
                .andExpect(jsonPath("$[1].tipo")
                        .value("APLICACAO"))
                .andExpect(jsonPath("$[1].dataReferencia")
                        .value("2026-10-01"))
                .andExpect(jsonPath("$[1].dataLiberacaoCalculada")
                        .value("2026-10-11"))
                .andExpect(jsonPath("$[1].cancelado")
                        .value(false));
    }

    // ---------------------------------------------------------
    // RD06-06:
    // Histórico preserva registros cancelados após alteração.
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD06-06: Histórico preserva aplicação cancelada")
    void consultarHistoricoAposAlteracaoECancelamento()
            throws Exception {

        Long idA = registrarAplicacao(
                produtoA, DATA_A, LIBERACAO_A
        );

        Long idB = registrarAplicacao(
                produtoB, DATA_B, LIBERACAO_B
        );

        alterarCarencia(produtoA, 20);
        alterarCarencia(produtoB, 30);

        String motivo = "Aplicação registrada por engano";

        cancelarAplicacao(idB, motivo);

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(
                        get("/talhoes/{id}/historico",
                                talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))

                // Aplicação B cancelada, mas preservada.
                .andExpect(jsonPath("$[0].id")
                        .value(idB.intValue()))
                .andExpect(jsonPath("$[0].dataLiberacaoCalculada")
                        .value("2026-10-20"))
                .andExpect(jsonPath("$[0].cancelado")
                        .value(true))
                .andExpect(jsonPath("$[0].motivoCancelamento")
                        .value(motivo))
                .andExpect(jsonPath("$[0].dataHoraCancelamento")
                        .exists())

                // Aplicação A permanece ativa.
                .andExpect(jsonPath("$[1].id")
                        .value(idA.intValue()))
                .andExpect(jsonPath("$[1].dataLiberacaoCalculada")
                        .value("2026-10-11"))
                .andExpect(jsonPath("$[1].cancelado")
                        .value(false));

        verificarLiberacaoTalhao(LIBERACAO_A);
    }

    // ---------------------------------------------------------
    // Métodos auxiliares
    // ---------------------------------------------------------

    private Long registrarAplicacao(
            Defensivo defensivo,
            LocalDate dataAplicacao,
            LocalDate liberacaoEsperada) throws Exception {

        String json = """
                {
                    "talhaoId": %d,
                    "defensivoId": %d,
                    "dataAplicacao": "%s"
                }
                """.formatted(
                talhao.getId(),
                defensivo.getId(),
                dataAplicacao
        );

        mockMvc.perform(post("/aplicacoes")
                        .contentType(APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataLiberacaoCalculada")
                        .value(liberacaoEsperada.toString()));

        entityManager.flush();
        entityManager.clear();

        List<Aplicacao> aplicacoes = aplicacaoRepository
                .buscarHistoricoPorTalhao(talhao.getId());

        return aplicacoes.stream()
                .filter(a -> a.getDefensivo().getId()
                        .equals(defensivo.getId()))
                .filter(a -> a.getDataAplicacao()
                        .equals(dataAplicacao))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private void alterarCarencia(
            Defensivo defensivo,
            int novaCarencia) throws Exception {

        String json = """
                {
                    "nomeComercial": "%s",
                    "principioAtivo": "%s",
                    "diasCarencia": %d
                }
                """.formatted(
                defensivo.getNomeComercial(),
                defensivo.getPrincipioAtivo(),
                novaCarencia
        );

        mockMvc.perform(
                        put("/defensivos/{id}", defensivo.getId())
                                .contentType(APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diasCarencia")
                        .value(novaCarencia));

        entityManager.flush();
        entityManager.clear();
    }

    private void cancelarAplicacao(
            Long id, String motivo) throws Exception {

        String json = """
                {
                    "motivo": "%s"
                }
                """.formatted(motivo);

        mockMvc.perform(
                        patch("/aplicacoes/{id}/cancelamento", id)
                                .contentType(APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelada").value(true));

        entityManager.flush();
        entityManager.clear();
    }

    private void verificarAplicacao(
            Long id,
            Defensivo defensivo,
            LocalDate dataAplicacao,
            LocalDate liberacaoEsperada,
            boolean cancelada) {

        Aplicacao aplicacao = aplicacaoRepository
                .findById(id)
                .orElseThrow();

        assertThat(aplicacao.getTalhao().getId())
                .isEqualTo(talhao.getId());

        assertThat(aplicacao.getDefensivo().getId())
                .isEqualTo(defensivo.getId());

        assertThat(aplicacao.getDataAplicacao())
                .isEqualTo(dataAplicacao);

        assertThat(aplicacao.getDataLiberacaoCalculada())
                .isEqualTo(liberacaoEsperada);

        assertThat(aplicacao.isCancelada())
                .isEqualTo(cancelada);
    }

    private void verificarLiberacaoTalhao(
            LocalDate liberacaoEsperada) {

        entityManager.flush();
        entityManager.clear();

        Talhao talhaoAtual = talhaoRepository
                .findById(talhao.getId())
                .orElseThrow();

        assertThat(talhaoAtual.getDataLiberacao())
                .isEqualTo(liberacaoEsperada);
    }
}