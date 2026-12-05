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
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * RD-04 / D4 - Imutabilidade de aplicações e colheitas.
 *
 * Também complementa o RD-06 / D6, verificando a proteção
 * dos dados cadastrais associados ao histórico.
 */
@SpringBootTest
@Transactional
@WithMockUser(
        username = "gestor@agrosafe.com",
        roles = "GESTOR"
)
class ImutabilidadeRegistrosIntegracaoTest {

    private static final LocalDate DATA_APLICACAO =
            LocalDate.of(2026, 11, 1);

    private static final LocalDate DATA_LIBERACAO =
            LocalDate.of(2026, 11, 11);

    private static final LocalDate DATA_COLHEITA =
            LocalDate.of(2026, 11, 15);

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

        talhao = talhaoRepository.saveAndFlush(
                new Talhao(
                        "RD04-A1",
                        new BigDecimal("12.00"),
                        "Soja"
                )
        );

        defensivo = defensivoRepository.saveAndFlush(
                new Defensivo("Produto A", "Principio A", 10)
        );
    }

    // ---------------------------------------------------------
    // RD-04: Imutabilidade de aplicações
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD04-01: Aplicação não pode ser editada pela API")
    void aplicacaoNaoPodeSerEditada() throws Exception {

        Aplicacao aplicacao = criarAplicacao(false);

        String json = """
                {
                    "talhaoId": %d,
                    "defensivoId": %d,
                    "dataAplicacao": "2026-11-05"
                }
                """.formatted(
                talhao.getId(),
                defensivo.getId()
        );

        mockMvc.perform(put("/aplicacoes/" + aplicacao.getId())
                        .contentType(APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is(anyOf(is(404), is(405))));

        verificarAplicacaoPreservada(aplicacao.getId(), false);
    }

    @Test
    @DisplayName("RD04-02: Aplicação não pode ser excluída pela API")
    void aplicacaoNaoPodeSerExcluida() throws Exception {

        Aplicacao aplicacao = criarAplicacao(false);

        mockMvc.perform(delete("/aplicacoes/" + aplicacao.getId()))
                .andExpect(status().is(anyOf(is(404), is(405))));

        verificarAplicacaoPreservada(aplicacao.getId(), false);
    }

    // ---------------------------------------------------------
    // RD-04: Imutabilidade de colheitas
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD04-03: Colheita não pode ser editada pela API")
    void colheitaNaoPodeSerEditada() throws Exception {

        Colheita colheita = criarColheita(false);

        String json = """
                {
                    "talhaoId": %d,
                    "dataColheita": "2026-11-20",
                    "quantidade": 999
                }
                """.formatted(talhao.getId());

        mockMvc.perform(put("/colheitas/" + colheita.getId())
                        .contentType(APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is(anyOf(is(404), is(405))));

        verificarColheitaPreservada(colheita.getId(), false);
    }

    @Test
    @DisplayName("RD04-04: Colheita não pode ser excluída pela API")
    void colheitaNaoPodeSerExcluida() throws Exception {

        Colheita colheita = criarColheita(false);

        mockMvc.perform(delete("/colheitas/" + colheita.getId()))
                .andExpect(status().is(anyOf(is(404), is(405))));

        verificarColheitaPreservada(colheita.getId(), false);
    }

    // ---------------------------------------------------------
    // RD-04 e RD-06: Proteção dos dados associados ao histórico
    // ---------------------------------------------------------

    @ParameterizedTest(name = "Aplicação cancelada: {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("RD04-05/06: Talhão com aplicação não pode ser excluído")
    void talhaoComAplicacaoNaoPodeSerExcluido(boolean cancelada)
            throws Exception {

        Aplicacao aplicacao = criarAplicacao(cancelada);

        mockMvc.perform(delete("/talhoes/" + talhao.getId()))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail")
                        .value(containsString("histórico")));

        verificarAplicacaoPreservada(
                aplicacao.getId(), cancelada
        );

        assertThat(talhaoRepository.existsById(talhao.getId()))
                .isTrue();
    }

    @ParameterizedTest(name = "Aplicação cancelada: {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("RD04-07/08: Defensivo com aplicação não pode ser excluído")
    void defensivoComAplicacaoNaoPodeSerExcluido(boolean cancelada)
            throws Exception {

        Aplicacao aplicacao = criarAplicacao(cancelada);

        mockMvc.perform(delete("/defensivos/" + defensivo.getId()))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail")
                        .value(containsString("histórico")));

        verificarAplicacaoPreservada(
                aplicacao.getId(), cancelada
        );

        assertThat(defensivoRepository.existsById(defensivo.getId()))
                .isTrue();
    }

    @ParameterizedTest(name = "Colheita cancelada: {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("RD04-09/10: Talhão com colheita não pode ser excluído")
    void talhaoComColheitaNaoPodeSerExcluido(boolean cancelada)
            throws Exception {

        Colheita colheita = criarColheita(cancelada);

        mockMvc.perform(delete("/talhoes/" + talhao.getId()))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail")
                        .value(containsString("histórico")));

        verificarColheitaPreservada(
                colheita.getId(), cancelada
        );

        assertThat(talhaoRepository.existsById(talhao.getId()))
                .isTrue();
    }

    // ---------------------------------------------------------
    // Métodos auxiliares: criação dos registros
    // ---------------------------------------------------------

    private Aplicacao criarAplicacao(boolean cancelada) {

        Aplicacao aplicacao = new Aplicacao(
                talhao,
                defensivo,
                operador,
                DATA_APLICACAO,
                DATA_LIBERACAO
        );

        if (cancelada) {
            aplicacao.cancelar(
                    "Cancelamento para teste",
                    gestor,
                    LocalDateTime.of(2026, 11, 16, 10, 0)
            );
        }

        return aplicacaoRepository.saveAndFlush(aplicacao);
    }

    private Colheita criarColheita(boolean cancelada) {

        Colheita colheita = new Colheita(
                talhao,
                operador,
                DATA_COLHEITA,
                new BigDecimal("500.00")
        );

        if (cancelada) {
            colheita.cancelar(
                    "Cancelamento para teste",
                    gestor,
                    LocalDateTime.of(2026, 11, 16, 10, 0)
            );
        }

        return colheitaRepository.saveAndFlush(colheita);
    }

    // ---------------------------------------------------------
    // Métodos auxiliares: verificação da integridade
    // ---------------------------------------------------------

    private void verificarAplicacaoPreservada(
            Long id, boolean cancelada) {

        entityManager.flush();
        entityManager.clear();

        Aplicacao depois = aplicacaoRepository.findById(id)
                .orElseThrow();

        assertThat(depois.getTalhao().getId())
                .isEqualTo(talhao.getId());

        assertThat(depois.getDefensivo().getId())
                .isEqualTo(defensivo.getId());

        assertThat(depois.getUsuario().getId())
                .isEqualTo(operador.getId());

        assertThat(depois.getDataAplicacao())
                .isEqualTo(DATA_APLICACAO);

        assertThat(depois.getDataLiberacaoCalculada())
                .isEqualTo(DATA_LIBERACAO);

        assertThat(depois.isCancelada())
                .isEqualTo(cancelada);
    }

    private void verificarColheitaPreservada(
            Long id, boolean cancelada) {

        entityManager.flush();
        entityManager.clear();

        Colheita depois = colheitaRepository.findById(id)
                .orElseThrow();

        assertThat(depois.getTalhao().getId())
                .isEqualTo(talhao.getId());

        assertThat(depois.getUsuario().getId())
                .isEqualTo(operador.getId());

        assertThat(depois.getDataColheita())
                .isEqualTo(DATA_COLHEITA);

        assertThat(depois.getQuantidade())
                .isEqualByComparingTo("500.00");

        assertThat(depois.isCancelada())
                .isEqualTo(cancelada);
    }
}
