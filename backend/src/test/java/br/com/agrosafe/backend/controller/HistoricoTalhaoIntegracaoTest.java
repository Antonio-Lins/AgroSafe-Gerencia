package br.com.agrosafe.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.defensivo.DefensivoRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;
import br.com.agrosafe.backend.usuario.Perfil;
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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;


@SpringBootTest
@Transactional
class HistoricoTalhaoIntegracaoTest {

    private static final String EMAIL_GESTOR = "gestor@agrosafe.com";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @Autowired
    private DefensivoRepository defensivoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AplicacaoRepository aplicacaoRepository;

    @Autowired
    private ColheitaRepository colheitaRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // Monta o MockMvc com a cadeia de segurança de verdade (SecurityConfig).
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // ------------------------------------------------------------------
    // Cenário 1: ver o histórico do talhão
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-01: histórico vem do mais recente ao mais antigo, misturando aplicações e colheitas")
    void historicoVemDoMaisRecenteAoMaisAntigo() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 1));
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].tipo").value("COLHEITA"))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-20"))
                .andExpect(jsonPath("$[1].tipo").value("APLICACAO"))
                .andExpect(jsonPath("$[1].dataReferencia").value("2026-10-10"))
                .andExpect(jsonPath("$[2].tipo").value("APLICACAO"))
                .andExpect(jsonPath("$[2].dataReferencia").value("2026-10-01"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-02: aplicação mostra defensivo, data e liberação calculada")
    void aplicacaoMostraDefensivoDataELiberacao() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("APLICACAO"))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].defensivoNome").value("Produto A"))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-10"))
                .andExpect(jsonPath("$[0].dataLiberacaoCalculada").value("2026-10-25"))
                .andExpect(jsonPath("$[0].cancelado").value(false));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-03: colheita mostra data e quantidade")
    void colheitaMostraDataEQuantidade() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("COLHEITA"))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-20"))
                .andExpect(jsonPath("$[0].quantidade").value(500.5))
                .andExpect(jsonPath("$[0].cancelado").value(false));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-04: o histórico traz só os registros do talhão consultado")
    void historicoNaoMisturaRegistrosDeOutroTalhao() throws Exception {
        Talhao a1 = salvarTalhao("A1");
        Talhao b2 = salvarTalhao("B2");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(a1, defensivo, LocalDate.of(2026, 10, 10));
        salvarAplicacao(b2, defensivo, LocalDate.of(2026, 10, 11));
        salvarColheita(b2, LocalDate.of(2026, 10, 30), "80");

        mockMvc.perform(get("/talhoes/{id}/historico", a1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-10"));
    }

    // ------------------------------------------------------------------
    // Cenário 2: registros cancelados aparecem marcados
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-05: aplicação cancelada aparece marcada, com motivo, e a ativa não")
    void aplicacaoCanceladaApareceMarcadaComMotivo() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        Aplicacao cancelada = salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 1));
        cancelada.cancelar("Aplicação lançada no talhão errado", usuarioGestor(),
                LocalDateTime.of(2026, 10, 12, 9, 30));
        aplicacaoRepository.saveAndFlush(cancelada);

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                // O registro cancelado continua no histórico, marcado e com o motivo.
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-10"))
                .andExpect(jsonPath("$[0].cancelado").value(true))
                .andExpect(jsonPath("$[0].motivoCancelamento").value("Aplicação lançada no talhão errado"))
                .andExpect(jsonPath("$[0].dataHoraCancelamento").exists())
                .andExpect(jsonPath("$[0].defensivoNome").value("Produto A"))
                // O registro ativo não vem marcado.
                .andExpect(jsonPath("$[1].cancelado").value(false))
                .andExpect(jsonPath("$[1].motivoCancelamento").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-06: colheita cancelada aparece marcada, com motivo")
    void colheitaCanceladaApareceMarcadaComMotivo() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Colheita colheita = salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");
        colheita.cancelar("Quantidade digitada errada", usuarioGestor(),
                LocalDateTime.of(2026, 10, 21, 14, 0));
        colheitaRepository.saveAndFlush(colheita);

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tipo").value("COLHEITA"))
                .andExpect(jsonPath("$[0].cancelado").value(true))
                .andExpect(jsonPath("$[0].motivoCancelamento").value("Quantidade digitada errada"))
                .andExpect(jsonPath("$[0].dataHoraCancelamento").exists())
                .andExpect(jsonPath("$[0].quantidade").value(500.5));
    }

    // ------------------------------------------------------------------
    // Cenário 3: talhão sem registros
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-07: talhão sem aplicações nem colheitas devolve 200 e lista vazia")
    void talhaoSemRegistrosDevolveListaVazia() throws Exception {
        Talhao talhao = salvarTalhao("A1");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ------------------------------------------------------------------
    // Cenário 4: Operador consulta em modo leitura
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("CT-23-08: Operador vê o histórico normalmente")
    void operadorVeOHistorico() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].tipo").value("COLHEITA"))
                .andExpect(jsonPath("$[1].tipo").value("APLICACAO"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("CT-23-09: Operador não consegue cancelar uma aplicação do histórico (403)")
    void operadorNaoCancelaAplicacao() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        Aplicacao aplicacao = salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));

        mockMvc.perform(patch("/aplicacoes/{id}/cancelamento", aplicacao.getId())
                        .contentType(APPLICATION_JSON)
                        .content("{\"motivo\": \"Tentativa do operador\"}"))
                .andExpect(status().isForbidden());

        assertThat(aplicacaoRepository.findById(aplicacao.getId()).orElseThrow().isCancelada()).isFalse();
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("CT-23-10: Operador não consegue cancelar uma colheita do histórico (403)")
    void operadorNaoCancelaColheita() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Colheita colheita = salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(patch("/colheitas/{id}/cancelamento", colheita.getId())
                        .contentType(APPLICATION_JSON)
                        .content("{\"motivo\": \"Tentativa do operador\"}"))
                .andExpect(status().isForbidden());

        assertThat(colheitaRepository.findById(colheita.getId()).orElseThrow().isCancelada()).isFalse();
    }

    // ------------------------------------------------------------------
    // Cenário 5: talhão inexistente
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-11: talhão inexistente devolve 404 com a mensagem de não encontrado")
    void talhaoInexistenteDevolve404() throws Exception {
        mockMvc.perform(get("/talhoes/{id}/historico", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Talhão não encontrado."));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("CT-23-12: Operador também recebe 404 para talhão inexistente")
    void operadorTalhaoInexistenteDevolve404() throws Exception {
        mockMvc.perform(get("/talhoes/{id}/historico", 999999L))
                .andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------------
    // Autenticação e validação do identificador
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-23-13: consultar o histórico sem login devolve 401")
    void historicoSemLoginDevolve401() throws Exception {
        mockMvc.perform(get("/talhoes/{id}/historico", 1L))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-23-14: identificador inválido na URL devolve 400")
    void identificadorInvalidoDevolve400() throws Exception {
        mockMvc.perform(get("/talhoes/{id}/historico", "abc"))
                .andExpect(status().isBadRequest());
    }


    // ------------------------------------------------------------------
    // US-25: autor, data/hora do registro e dados do cancelamento
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-25-01: aplicação ativa traz autor e data/hora do registro e cancelamento nulo")
    void aplicacaoAtivaTrazAutorEDataHoraSemCancelamento() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacaoRegistrada(talhao, defensivo, LocalDate.of(2026, 10, 10),
                LocalDateTime.of(2026, 10, 10, 8, 15));

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("APLICACAO"))
                .andExpect(jsonPath("$[0].autorRegistro").value(usuarioGestor().getNome()))
                .andExpect(jsonPath("$[0].dataHoraRegistro").value("2026-10-10T08:15:00"))
                .andExpect(jsonPath("$[0].cancelado").value(false))
                .andExpect(jsonPath("$[0].motivoCancelamento").doesNotExist())
                .andExpect(jsonPath("$[0].autorCancelamento").doesNotExist())
                .andExpect(jsonPath("$[0].dataHoraCancelamento").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-25-02: colheita ativa traz autor e data/hora do registro e cancelamento nulo")
    void colheitaAtivaTrazAutorEDataHoraSemCancelamento() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Colheita colheita = new Colheita(talhao, usuarioGestor(), LocalDate.of(2026, 10, 20),
                new BigDecimal("500.50"));
        colheita.registrarEm(LocalDateTime.of(2026, 10, 20, 17, 45));
        colheitaRepository.saveAndFlush(colheita);

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("COLHEITA"))
                .andExpect(jsonPath("$[0].autorRegistro").value(usuarioGestor().getNome()))
                .andExpect(jsonPath("$[0].dataHoraRegistro").value("2026-10-20T17:45:00"))
                .andExpect(jsonPath("$[0].cancelado").value(false))
                .andExpect(jsonPath("$[0].motivoCancelamento").doesNotExist())
                .andExpect(jsonPath("$[0].autorCancelamento").doesNotExist())
                .andExpect(jsonPath("$[0].dataHoraCancelamento").doesNotExist());
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-25-03: aplicação cancelada traz motivo, autor e data/hora do cancelamento")
    void aplicacaoCanceladaTrazDadosDoCancelamento() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        Usuario operador = salvarUsuario("Operador Teste", "operador.teste@agrosafe.com", Perfil.OPERADOR);
        Aplicacao aplicacao = new Aplicacao(talhao, defensivo, operador, LocalDate.of(2026, 10, 10),
                defensivo.calcularDataLiberacao(LocalDate.of(2026, 10, 10)));
        aplicacao.registrarEm(LocalDateTime.of(2026, 10, 10, 8, 15));
        aplicacao.cancelar("Aplicação lançada no talhão errado", usuarioGestor(),
                LocalDateTime.of(2026, 10, 12, 9, 30));
        aplicacaoRepository.saveAndFlush(aplicacao);

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].autorRegistro").value("Operador Teste"))
                .andExpect(jsonPath("$[0].dataHoraRegistro").value("2026-10-10T08:15:00"))
                .andExpect(jsonPath("$[0].cancelado").value(true))
                .andExpect(jsonPath("$[0].motivoCancelamento").value("Aplicação lançada no talhão errado"))
                .andExpect(jsonPath("$[0].autorCancelamento").value(usuarioGestor().getNome()))
                .andExpect(jsonPath("$[0].dataHoraCancelamento").value("2026-10-12T09:30:00"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-25-04: colheita cancelada traz motivo, autor e data/hora do cancelamento")
    void colheitaCanceladaTrazDadosDoCancelamento() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Usuario operador = salvarUsuario("Operador Teste", "operador.teste@agrosafe.com", Perfil.OPERADOR);
        Colheita colheita = new Colheita(talhao, operador, LocalDate.of(2026, 10, 20),
                new BigDecimal("500.50"));
        colheita.registrarEm(LocalDateTime.of(2026, 10, 20, 17, 45));
        colheita.cancelar("Quantidade digitada errada", usuarioGestor(),
                LocalDateTime.of(2026, 10, 21, 14, 0));
        colheitaRepository.saveAndFlush(colheita);

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].autorRegistro").value("Operador Teste"))
                .andExpect(jsonPath("$[0].dataHoraRegistro").value("2026-10-20T17:45:00"))
                .andExpect(jsonPath("$[0].cancelado").value(true))
                .andExpect(jsonPath("$[0].motivoCancelamento").value("Quantidade digitada errada"))
                .andExpect(jsonPath("$[0].autorCancelamento").value(usuarioGestor().getNome()))
                .andExpect(jsonPath("$[0].dataHoraCancelamento").value("2026-10-21T14:00:00"));
    }

    @Test
    @WithMockUser(username = EMAIL_GESTOR, roles = "GESTOR")
    @DisplayName("CT-25-05: fluxo real — registrar e cancelar pela API grava autor e data/hora no histórico")
    void fluxoRealRegistrarECancelarPelaApi() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        usuarioGestor();

        String corpo = """
                {"talhaoId": %d, "defensivoId": %d, "dataAplicacao": "2026-10-10"}
                """.formatted(talhao.getId(), defensivo.getId());
        String resposta = mockMvc.perform(post("/aplicacoes")
                        .contentType(APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long id = Long.valueOf(resposta.replaceAll("(?s).*\"id\"\\s*:\\s*(\\d+).*", "$1"));

        // Recém-registrada: autor e hora preenchidos, nada de cancelamento.
        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].autorRegistro").value(usuarioGestor().getNome()))
                .andExpect(jsonPath("$[0].dataHoraRegistro").isNotEmpty())
                .andExpect(jsonPath("$[0].cancelado").value(false))
                .andExpect(jsonPath("$[0].dataHoraCancelamento").doesNotExist());

        mockMvc.perform(patch("/aplicacoes/{id}/cancelamento", id)
                        .contentType(APPLICATION_JSON)
                        .content("{\"motivo\": \"Registrada por engano\"}"))
                .andExpect(status().isOk());

        // Cancelada: motivo, quem cancelou e quando.
        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cancelado").value(true))
                .andExpect(jsonPath("$[0].motivoCancelamento").value("Registrada por engano"))
                .andExpect(jsonPath("$[0].autorCancelamento").value(usuarioGestor().getNome()))
                .andExpect(jsonPath("$[0].dataHoraCancelamento").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-25-06: registro antigo, sem hora gravada, devolve dataHoraRegistro nula mas mantém o autor")
    void registroAnteriorAMigrationNaoTemDataHora() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        Aplicacao antiga = salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        // Simula um registro anterior à V4: a coluna registrada_em fica nula.
        ReflectionTestUtils.setField(antiga, "registradaEm", null);
        aplicacaoRepository.saveAndFlush(antiga);

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].autorRegistro").value(usuarioGestor().getNome()))
                .andExpect(jsonPath("$[0].dataHoraRegistro").doesNotExist());
    }

    // ------------------------------------------------------------------
    // US-24: filtros do histórico
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-01: filtra por período, inclusive nas datas limite")
    void filtraPorPeriodoInclusivo() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 9, 30));
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 1));
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        salvarColheita(talhao, LocalDate.of(2026, 10, 15), "500.50");
        salvarColheita(talhao, LocalDate.of(2026, 10, 16), "300");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId())
                        .param("dataInicio", "2026-10-01")
                        .param("dataFim", "2026-10-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-15"))
                .andExpect(jsonPath("$[1].dataReferencia").value("2026-10-10"))
                .andExpect(jsonPath("$[2].dataReferencia").value("2026-10-01"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-02: só data inicial ou só data final também filtram")
    void filtraComApenasUmaDasDatas() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 9, 30));
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId())
                        .param("dataInicio", "2026-10-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-10"));

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId())
                        .param("dataFim", "2026-09-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-09-30"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-03: tipo APLICACAO devolve só aplicações")
    void filtraPorTipoAplicacao() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 1));
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()).param("tipo", "APLICACAO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].tipo", everyItem(is("APLICACAO"))));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-04: tipo COLHEITA devolve só colheitas")
    void filtraPorTipoColheita() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 1));
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");
        salvarColheita(talhao, LocalDate.of(2026, 10, 25), "300");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()).param("tipo", "COLHEITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].tipo", everyItem(is("COLHEITA"))))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-25"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-05: defensivoId devolve só as aplicações desse defensivo (sem colheitas)")
    void filtraPorDefensivo() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo produtoA = salvarDefensivo("Produto A", 15);
        Defensivo produtoB = salvarDefensivo("Produto B", 10);
        salvarAplicacao(talhao, produtoA, LocalDate.of(2026, 10, 1));
        salvarAplicacao(talhao, produtoB, LocalDate.of(2026, 10, 5));
        salvarAplicacao(talhao, produtoA, LocalDate.of(2026, 10, 10));
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId())
                        .param("defensivoId", String.valueOf(produtoA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].tipo", everyItem(is("APLICACAO"))))
                .andExpect(jsonPath("$[*].defensivoNome", everyItem(is("Produto A"))))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-10"))
                .andExpect(jsonPath("$[1].dataReferencia").value("2026-10-01"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-06: tipo COLHEITA combinado com defensivoId devolve 200 e lista vazia")
    void colheitaComDefensivoDevolveListaVazia() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 1));
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId())
                        .param("tipo", "COLHEITA")
                        .param("defensivoId", String.valueOf(defensivo.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-07: combina período, tipo e defensivo")
    void combinaPeriodoTipoEDefensivo() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo produtoA = salvarDefensivo("Produto A", 15);
        Defensivo produtoB = salvarDefensivo("Produto B", 10);
        salvarAplicacao(talhao, produtoA, LocalDate.of(2026, 9, 20));   // fora do período
        salvarAplicacao(talhao, produtoB, LocalDate.of(2026, 10, 5));   // outro defensivo
        salvarAplicacao(talhao, produtoA, LocalDate.of(2026, 10, 10));  // atende
        salvarColheita(talhao, LocalDate.of(2026, 10, 12), "500.50");   // outro tipo

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId())
                        .param("dataInicio", "2026-10-01")
                        .param("dataFim", "2026-10-31")
                        .param("tipo", "APLICACAO")
                        .param("defensivoId", String.valueOf(produtoA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-10"))
                .andExpect(jsonPath("$[0].defensivoNome").value("Produto A"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-08: filtro sem resultados devolve 200 e lista vazia")
    void filtroSemResultadosDevolveListaVazia() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 1));

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId())
                        .param("dataInicio", "2027-01-01")
                        .param("dataFim", "2027-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-09: data inicial posterior à final devolve 400 com a mensagem de período inválido")
    void periodoInvalidoDevolve400() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId())
                        .param("dataInicio", "2026-10-31")
                        .param("dataFim", "2026-10-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("Período inválido")));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-10: sem parâmetros o histórico continua completo, com a auditoria da US-25")
    void semFiltrosMantemHistoricoCompletoComAuditoria() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].tipo").value("COLHEITA"))
                .andExpect(jsonPath("$[1].tipo").value("APLICACAO"))
                .andExpect(jsonPath("$[*].autorRegistro", everyItem(is("Gestor AgroSafe"))));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-11: o filtro continua devolvendo registros cancelados com os dados de cancelamento")
    void filtroMantemRegistrosCancelados() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        Aplicacao aplicacao = salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        aplicacao.cancelar("Lançada no talhão errado", usuarioGestor(), LocalDateTime.of(2026, 10, 11, 9, 0));
        aplicacaoRepository.saveAndFlush(aplicacao);

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()).param("tipo", "APLICACAO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].cancelado").value(true))
                .andExpect(jsonPath("$[0].motivoCancelamento").value("Lançada no talhão errado"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("CT-24-12: Operador também consegue filtrar o histórico")
    void operadorFiltraHistorico() throws Exception {
        Talhao talhao = salvarTalhao("A1");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(talhao, defensivo, LocalDate.of(2026, 10, 10));
        salvarColheita(talhao, LocalDate.of(2026, 10, 20), "500.50");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()).param("tipo", "COLHEITA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tipo").value("COLHEITA"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-13: o filtro não mistura registros de outro talhão")
    void filtroNaoMisturaOutroTalhao() throws Exception {
        Talhao a1 = salvarTalhao("A1");
        Talhao b2 = salvarTalhao("B2");
        Defensivo defensivo = salvarDefensivo("Produto A", 15);
        salvarAplicacao(a1, defensivo, LocalDate.of(2026, 10, 10));
        salvarAplicacao(b2, defensivo, LocalDate.of(2026, 10, 11));

        mockMvc.perform(get("/talhoes/{id}/historico", a1.getId())
                        .param("defensivoId", String.valueOf(defensivo.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dataReferencia").value("2026-10-10"));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-14: talhão inexistente com filtros continua devolvendo 404")
    void talhaoInexistenteComFiltrosDevolve404() throws Exception {
        mockMvc.perform(get("/talhoes/{id}/historico", 999999L).param("tipo", "APLICACAO"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Talhão não encontrado."));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-24-15: tipo desconhecido ou data mal formatada devolve 400")
    void parametrosInvalidosDevolvem400() throws Exception {
        Talhao talhao = salvarTalhao("A1");

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()).param("tipo", "PLANTIO"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()).param("dataInicio", "01/10/2026"))
                .andExpect(status().isBadRequest());
    }

    private Talhao salvarTalhao(String codigo) {
        return talhaoRepository.saveAndFlush(new Talhao(codigo, new BigDecimal("12.00"), "Soja"));
    }

    private Defensivo salvarDefensivo(String nome, int diasCarencia) {
        return defensivoRepository.saveAndFlush(new Defensivo(nome, "Glifosato", diasCarencia));
    }

    /** A carga inicial (DataInitializer) cria o gestor; se faltar, o teste cria. */
    private Usuario usuarioGestor() {
        return usuarioRepository.findByEmailIgnoreCase(EMAIL_GESTOR)
                .orElseGet(() -> usuarioRepository.saveAndFlush(
                        new Usuario("Gestor AgroSafe", EMAIL_GESTOR, "hash", Perfil.GESTOR)));
    }

    private Aplicacao salvarAplicacao(Talhao talhao, Defensivo defensivo, LocalDate dataAplicacao) {
        return aplicacaoRepository.saveAndFlush(new Aplicacao(talhao, defensivo, usuarioGestor(),
                dataAplicacao, defensivo.calcularDataLiberacao(dataAplicacao)));
    }

    private Colheita salvarColheita(Talhao talhao, LocalDate dataColheita, String quantidade) {
        return colheitaRepository.saveAndFlush(
                new Colheita(talhao, usuarioGestor(), dataColheita, new BigDecimal(quantidade)));
    }

    private Usuario salvarUsuario(String nome, String email, Perfil perfil) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> usuarioRepository.saveAndFlush(new Usuario(nome, email, "hash", perfil)));
    }

    private Aplicacao salvarAplicacaoRegistrada(Talhao talhao, Defensivo defensivo,
                                                LocalDate dataAplicacao, LocalDateTime registradaEm) {
        Aplicacao aplicacao = new Aplicacao(talhao, defensivo, usuarioGestor(),
                dataAplicacao, defensivo.calcularDataLiberacao(dataAplicacao));
        aplicacao.registrarEm(registradaEm);
        return aplicacaoRepository.saveAndFlush(aplicacao);
    }
}