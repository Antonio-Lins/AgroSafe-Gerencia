package br.com.agrosafe.backend.controller;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.defensivo.DefensivoRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * RD-05 / D5 - Cancelamento justificado.
 *
 * Verifica as validações HTTP do motivo e a persistência
 * completa dos dados de auditoria, preservando os registros
 * originais de aplicações e colheitas.
 */
@SpringBootTest
@Transactional
@Import(CancelamentoIntegracaoTest.ConfigRelogio.class)
@WithMockUser(
        username = "gestor@agrosafe.com",
        roles = "GESTOR"
)
class CancelamentoIntegracaoTest {

    private static final LocalDate DATA_APLICACAO =
            LocalDate.of(2026, 11, 1);

    private static final LocalDate DATA_LIBERACAO =
            LocalDate.of(2026, 11, 11);

    private static final LocalDate DATA_COLHEITA =
            LocalDate.of(2026, 11, 15);

    private static final LocalDateTime DATA_CANCELAMENTO =
            LocalDateTime.of(2026, 12, 5, 10, 0);

    @TestConfiguration
    static class ConfigRelogio {

        @Bean
        @Primary
        Clock clockTesteRD05() {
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
    private ColheitaRepository colheitaRepository;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @Autowired
    private DefensivoRepository defensivoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;

    private Talhao talhao;
    private Defensivo defensivo;
    private Usuario operador;
    private Usuario gestor;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        gestor = usuarioRepository
                .findByEmailIgnoreCase("gestor@agrosafe.com")
                .orElseThrow();

        operador = usuarioRepository
                .findByEmailIgnoreCase("operador@agrosafe.com")
                .orElseThrow();

        talhao = new Talhao(
                "RD05-A1",
                new BigDecimal("12.00"),
                "Soja"
        );

        talhao.setDataLiberacao(DATA_LIBERACAO);

        talhao = talhaoRepository.saveAndFlush(talhao);

        defensivo = defensivoRepository.saveAndFlush(
                new Defensivo("Produto A", "Principio A", 10)
        );
    }

    // ---------------------------------------------------------
    // RD-05: Motivos inválidos
    // ---------------------------------------------------------

    static Stream<Arguments> motivosInvalidos() {

        return Stream.of("aplicacoes", "colheitas")
                .flatMap(tipo -> Stream.of(
                        Arguments.of(
                                tipo, "Motivo ausente", "{}"
                        ),
                        Arguments.of(
                                tipo, "Motivo nulo",
                                "{\"motivo\":null}"
                        ),
                        Arguments.of(
                                tipo, "Motivo vazio",
                                "{\"motivo\":\"\"}"
                        ),
                        Arguments.of(
                                tipo, "Apenas espaços",
                                "{\"motivo\":\"   \"}"
                        ),
                        Arguments.of(
                                tipo, "501 caracteres",
                                "{\"motivo\":\""
                                        + "a".repeat(501)
                                        + "\"}"
                        )
                ));
    }

    @ParameterizedTest(name = "{0} - {1}")
    @MethodSource("motivosInvalidos")
    @DisplayName("RD-05: Cancelamento com motivo inválido")
    void cancelarComMotivoInvalido(
            String tipo,
            String cenario,
            String json) throws Exception {

        Long id = criarRegistro(tipo);

        mockMvc.perform(
                        patch("/{tipo}/{id}/cancelamento", tipo, id)
                                .contentType(APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.motivo").exists());

        verificarRegistro(
                tipo, id, false, null
        );

        // Um cancelamento recusado não pode alterar
        // a data de liberação do talhão.
        Talhao depois = talhaoRepository
                .findById(talhao.getId())
                .orElseThrow();

        assertThat(depois.getDataLiberacao())
                .isEqualTo(DATA_LIBERACAO);
    }

    // ---------------------------------------------------------
    // RD-05: Cancelamento válido e dados de auditoria
    // ---------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"aplicacoes", "colheitas"})
    @DisplayName("RD-05: Cancelamento grava auditoria completa")
    void cancelarComMotivoValido(String tipo)
            throws Exception {

        Long id = criarRegistro(tipo);

        String motivo = "Registro lançado incorretamente";

        String json = """
                {
                    "motivo": "  %s  "
                }
                """.formatted(motivo);

        mockMvc.perform(
                        patch("/{tipo}/{id}/cancelamento", tipo, id)
                                .contentType(APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelada").value(true))
                .andExpect(jsonPath("$.motivoCancelamento")
                        .value(motivo))
                .andExpect(jsonPath("$.canceladaPorId")
                        .value(gestor.getId().intValue()))
                .andExpect(jsonPath("$.canceladaEm").exists());

        verificarRegistro(
                tipo, id, true, motivo
        );
    }

    // ---------------------------------------------------------
    // RD-05: Valor limite permitido
    // ---------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"aplicacoes", "colheitas"})
    @DisplayName("RD-05: Motivo com 500 caracteres é aceito")
    void cancelarComMotivoNoLimite(String tipo)
            throws Exception {

        Long id = criarRegistro(tipo);

        String motivo = "a".repeat(500);

        String json = """
                {
                    "motivo": "%s"
                }
                """.formatted(motivo);

        mockMvc.perform(
                        patch("/{tipo}/{id}/cancelamento", tipo, id)
                                .contentType(APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelada").value(true))
                .andExpect(jsonPath("$.motivoCancelamento")
                        .value(motivo));

        verificarRegistro(
                tipo, id, true, motivo
        );
    }

    // ---------------------------------------------------------
    // RD-05: Preservação da auditoria original
    // ---------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"aplicacoes", "colheitas"})
    @DisplayName("RD-05: Cancelamento duplicado preserva auditoria")
    void cancelarRegistroJaCancelado(String tipo)
            throws Exception {

        Long id = criarRegistro(tipo);

        String motivoOriginal = "Cancelamento original";

        mockMvc.perform(
                        patch("/{tipo}/{id}/cancelamento", tipo, id)
                                .contentType(APPLICATION_JSON)
                                .content("""
                                        {
                                            "motivo": "Cancelamento original"
                                        }
                                        """))
                .andExpect(status().isOk());

        verificarRegistro(
                tipo, id, true, motivoOriginal
        );

        mockMvc.perform(
                        patch("/{tipo}/{id}/cancelamento", tipo, id)
                                .contentType(APPLICATION_JSON)
                                .content("""
                                        {
                                            "motivo": "Tentativa de alterar motivo"
                                        }
                                        """))
                .andExpect(status().isConflict());

        verificarRegistro(
                tipo, id, true, motivoOriginal
        );
    }

    // ---------------------------------------------------------
    // Métodos auxiliares: preparação dos dados
    // ---------------------------------------------------------

    private Long criarRegistro(String tipo) {

        if ("aplicacoes".equals(tipo)) {

            Aplicacao aplicacao = new Aplicacao(
                    talhao,
                    defensivo,
                    operador,
                    DATA_APLICACAO,
                    DATA_LIBERACAO
            );

            return aplicacaoRepository
                    .saveAndFlush(aplicacao)
                    .getId();
        }

        Colheita colheita = new Colheita(
                talhao,
                operador,
                DATA_COLHEITA,
                new BigDecimal("500.00")
        );

        return colheitaRepository
                .saveAndFlush(colheita)
                .getId();
    }

    // ---------------------------------------------------------
    // Métodos auxiliares: consulta e verificação
    // ---------------------------------------------------------

    private void verificarRegistro(
            String tipo,
            Long id,
            boolean cancelada,
            String motivo) {

        entityManager.flush();
        entityManager.clear();

        if ("aplicacoes".equals(tipo)) {
            verificarAplicacao(id, cancelada, motivo);
        } else {
            verificarColheita(id, cancelada, motivo);
        }
    }

    private void verificarAplicacao(
            Long id,
            boolean cancelada,
            String motivo) {

        Aplicacao aplicacao = aplicacaoRepository
                .findById(id)
                .orElseThrow();

        // Dados originais.
        assertThat(aplicacao.getTalhao().getId())
                .isEqualTo(talhao.getId());

        assertThat(aplicacao.getDefensivo().getId())
                .isEqualTo(defensivo.getId());

        assertThat(aplicacao.getUsuario().getId())
                .isEqualTo(operador.getId());

        assertThat(aplicacao.getDataAplicacao())
                .isEqualTo(DATA_APLICACAO);

        assertThat(aplicacao.getDataLiberacaoCalculada())
                .isEqualTo(DATA_LIBERACAO);

        // Dados do cancelamento.
        verificarAuditoria(
                aplicacao.isCancelada(),
                aplicacao.getMotivoCancelamento(),
                aplicacao.getCanceladaPor(),
                aplicacao.getCanceladaEm(),
                cancelada,
                motivo
        );
    }

    private void verificarColheita(
            Long id,
            boolean cancelada,
            String motivo) {

        Colheita colheita = colheitaRepository
                .findById(id)
                .orElseThrow();

        // Dados originais.
        assertThat(colheita.getTalhao().getId())
                .isEqualTo(talhao.getId());

        assertThat(colheita.getUsuario().getId())
                .isEqualTo(operador.getId());

        assertThat(colheita.getDataColheita())
                .isEqualTo(DATA_COLHEITA);

        assertThat(colheita.getQuantidade())
                .isEqualByComparingTo("500.00");

        // Dados do cancelamento.
        verificarAuditoria(
                colheita.isCancelada(),
                colheita.getMotivoCancelamento(),
                colheita.getCanceladaPor(),
                colheita.getCanceladaEm(),
                cancelada,
                motivo
        );
    }

    private void verificarAuditoria(
            boolean canceladaAtual,
            String motivoAtual,
            Usuario responsavelAtual,
            LocalDateTime horarioAtual,
            boolean canceladaEsperada,
            String motivoEsperado) {

        assertThat(canceladaAtual)
                .isEqualTo(canceladaEsperada);

        if (canceladaEsperada) {

            assertThat(motivoAtual)
                    .isEqualTo(motivoEsperado);

            assertThat(responsavelAtual)
                    .isNotNull();

            assertThat(responsavelAtual.getId())
                    .isEqualTo(gestor.getId());

            assertThat(horarioAtual)
                    .isEqualTo(DATA_CANCELAMENTO);

        } else {

            assertThat(motivoAtual).isNull();
            assertThat(responsavelAtual).isNull();
            assertThat(horarioAtual).isNull();
        }
    }
}

