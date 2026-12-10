package br.com.agrosafe.backend.controller;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.defensivo.DefensivoRepository;
import br.com.agrosafe.backend.lote.Lote;
import br.com.agrosafe.backend.lote.LoteRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import jakarta.persistence.EntityManager;
import org.springframework.http.MediaType;

/** US-34: consultar um lote e ver o que foi aplicado no talhão antes da colheita. */
@SpringBootTest
@Transactional
class LoteConsultaIntegracaoTest {

    private static final String USUARIO_DEMO = "operador@agrosafe.com";
    private static final String CODIGO_LOTE = "L-20261020-US34TEST";
    private static final LocalDate DATA_COLHEITA = LocalDate.of(2026, 10, 20);

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @Autowired
    private DefensivoRepository defensivoRepository;

    @Autowired
    private AplicacaoRepository aplicacaoRepository;

    @Autowired
    private ColheitaRepository colheitaRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;
    private Usuario gestor;
    private Talhao talhao;
    private Defensivo defensivo;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        gestor = usuarioRepository
                .findByEmailIgnoreCase("gestor@agrosafe.com")
                .orElseThrow();

        talhao = talhaoRepository.saveAndFlush(
                new Talhao("L34-A1", new BigDecimal("12.0"), "Soja"));

        defensivo = defensivoRepository.saveAndFlush(
                new Defensivo("Produto US34", "Ativo US34", 10));

        // Colheita de 20/10 com o lote já gerado (US-33).
        Colheita colheita = colheitaRepository.saveAndFlush(
                new Colheita(talhao, gestor, DATA_COLHEITA, new BigDecimal("500")));

        loteRepository.saveAndFlush(new Lote(CODIGO_LOTE, colheita, talhao));
    }

    private Aplicacao salvarAplicacao(LocalDate data) {
        return aplicacaoRepository.saveAndFlush(new Aplicacao(
                talhao,
                defensivo,
                gestor,
                data,
                defensivo.calcularDataLiberacao(data)));
    }

    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("Consultar um lote mostra colheita e aplicações até a data da colheita")
    void consultaLote() throws Exception {

        salvarAplicacao(LocalDate.of(2026, 10, 5));
        salvarAplicacao(DATA_COLHEITA); // no dia da colheita também entra

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(CODIGO_LOTE))
                .andExpect(jsonPath("$.talhaoCodigo").value("L34-A1"))
                .andExpect(jsonPath("$.dataColheita").value("2026-10-20"))
                .andExpect(jsonPath("$.quantidade").value(500))
                .andExpect(jsonPath("$.aplicacoes.length()").value(2))
                .andExpect(jsonPath("$.aplicacoes[0].defensivo").value("Produto US34"))
                .andExpect(jsonPath("$.aplicacoes[0].principioAtivo").value("Ativo US34"))
                .andExpect(jsonPath("$.aplicacoes[0].dataAplicacao").value("2026-10-05"))
                .andExpect(jsonPath("$.aplicacoes[0].dataLiberacao").value("2026-10-15"))
                .andExpect(jsonPath("$.aplicacoesCanceladas.length()").value(0))
                .andExpect(jsonPath("$.mensagem").doesNotExist());
    }

    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("Aplicações posteriores à colheita não entram")
    void aplicacaoPosteriorNaoEntra() throws Exception {

        salvarAplicacao(LocalDate.of(2026, 10, 5));
        salvarAplicacao(LocalDate.of(2026, 10, 21)); // depois da colheita

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aplicacoes.length()").value(1))
                .andExpect(jsonPath("$.aplicacoes[0].dataAplicacao").value("2026-10-05"))
                .andExpect(jsonPath("$.aplicacoesCanceladas.length()").value(0));
    }

    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("Aplicação cancelada aparece em seção separada, marcada como cancelada")
    void aplicacaoCanceladaFicaSeparada() throws Exception {

        salvarAplicacao(LocalDate.of(2026, 10, 5));

        Aplicacao cancelada = salvarAplicacao(LocalDate.of(2026, 10, 2));
        cancelada.cancelar("Lançada por engano", gestor, LocalDateTime.of(2026, 10, 3, 8, 0));
        aplicacaoRepository.saveAndFlush(cancelada);

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aplicacoes.length()").value(1))
                .andExpect(jsonPath("$.aplicacoes[0].cancelada").value(false))
                .andExpect(jsonPath("$.aplicacoesCanceladas.length()").value(1))
                .andExpect(jsonPath("$.aplicacoesCanceladas[0].cancelada").value(true))
                .andExpect(jsonPath("$.aplicacoesCanceladas[0].motivoCancelamento")
                        .value("Lançada por engano"));
    }

    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("Talhão sem aplicações mostra mensagem")
    void talhaoSemAplicacoes() throws Exception {

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aplicacoes.length()").value(0))
                .andExpect(jsonPath("$.mensagem")
                        .value("Não há aplicações anteriores a esta colheita."));
    }

    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("Lote inexistente informa que não foi encontrado")
    void loteInexistente() throws Exception {

        mockMvc.perform(get("/lotes/{codigo}", "L-NAO-EXISTE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Lote não encontrado."));
    }

    @Test
    @DisplayName("Sem login o acesso é recusado")
    void semLoginRecusa() throws Exception {

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("US-36: lote de colheita ativa aparece como ativo")
    void loteDeColheitaAtiva() throws Exception {

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(CODIGO_LOTE))
                .andExpect(jsonPath("$.cancelado").value(false))
                .andExpect(jsonPath("$.motivoCancelamento")
                        .doesNotExist());
    }


    @Test
    @WithMockUser(
            username = "gestor@agrosafe.com",
            roles = "GESTOR"
    )
    @DisplayName("US-36: cancelar colheita marca lote como cancelado")
    void cancelarColheitaMarcaLoteComoCancelado() throws Exception {

        Lote lote = loteRepository.findByCodigo(CODIGO_LOTE)
                .orElseThrow();

        Long loteId = lote.getId();
        Long colheitaId = lote.getColheita().getId();

        mockMvc.perform(patch(
                        "/colheitas/{id}/cancelamento", colheitaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motivo": "Colheita registrada por engano"
                            }
                            """))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(loteId.intValue()))
                .andExpect(jsonPath("$.codigo").value(CODIGO_LOTE))
                .andExpect(jsonPath("$.cancelado").value(true))
                .andExpect(jsonPath("$.motivoCancelamento")
                        .value("Colheita registrada por engano"))
                .andExpect(jsonPath("$.dataColheita")
                        .value("2026-10-20"))
                .andExpect(jsonPath("$.quantidade").value(500));
    }


    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("US-36: lote cancelado permanece consultável")
    void loteCanceladoPreservaRastreabilidade() throws Exception {

        salvarAplicacao(LocalDate.of(2026, 10, 5));

        Lote lote = loteRepository.findByCodigo(CODIGO_LOTE)
                .orElseThrow();

        Colheita colheita = lote.getColheita();

        colheita.cancelar(
                "Registro duplicado",
                gestor,
                LocalDateTime.of(2026, 10, 20, 10, 0)
        );

        colheitaRepository.saveAndFlush(colheita);

        entityManager.clear();

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(CODIGO_LOTE))
                .andExpect(jsonPath("$.cancelado").value(true))
                .andExpect(jsonPath("$.motivoCancelamento")
                        .value("Registro duplicado"))
                .andExpect(jsonPath("$.aplicacoes.length()").value(1))
                .andExpect(jsonPath("$.aplicacoes[0].defensivo")
                        .value("Produto US34"));
    }


    @Test
    @WithMockUser(
            username = "gestor@agrosafe.com",
            roles = "GESTOR"
    )
    @DisplayName("US-36: cancelar uma colheita não afeta outros lotes")
    void cancelarColheitaNaoAfetaOutrosLotes() throws Exception {

        String codigoSegundoLote = "L-US36-SEGUNDO";

        Colheita segundaColheita = colheitaRepository.saveAndFlush(
                new Colheita(
                        talhao,
                        gestor,
                        DATA_COLHEITA.plusDays(1),
                        new BigDecimal("200")
                )
        );

        loteRepository.saveAndFlush(
                new Lote(
                        codigoSegundoLote,
                        segundaColheita,
                        talhao
                )
        );

        Lote primeiroLote = loteRepository
                .findByCodigo(CODIGO_LOTE)
                .orElseThrow();

        mockMvc.perform(patch(
                        "/colheitas/{id}/cancelamento",
                        primeiroLote.getColheita().getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "motivo": "Colheita incorreta"
                            }
                            """))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/lotes/{codigo}", CODIGO_LOTE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelado").value(true));

        mockMvc.perform(get("/lotes/{codigo}", codigoSegundoLote))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelado").value(false))
                .andExpect(jsonPath("$.motivoCancelamento")
                        .doesNotExist())
                .andExpect(jsonPath("$.quantidade").value(200));
    }


}
