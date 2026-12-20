package br.com.agrosafe.backend.controller;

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

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * D6 - Preservação de histórico (US-07, US-09, US-21).
 *
 * Verifica que, depois de mudanças nos dados cadastrais (talhão, defensivo e
 * usuário) e de tentativas de exclusão recusadas, o histórico continua completo:
 * 0 registros perdidos, 100% com usuário associado e data de liberação intacta.
 */
@SpringBootTest
@Transactional
@WithMockUser(username = "gestor@agrosafe.com", roles = "GESTOR")
class HistoricoUsuarioPreservadoIntegracaoTest {

    private static final LocalDate DATA_APLICACAO = LocalDate.of(2026, 9, 1);
    private static final LocalDate DATA_LIBERACAO = LocalDate.of(2026, 9, 11);
    private static final LocalDate DATA_COLHEITA = LocalDate.of(2026, 9, 20);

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
    private Aplicacao aplicacao;
    private Colheita colheita;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // Usuário próprio do teste, para alterar nome/situação sem afetar os usuários de demonstração.
        operador = usuarioRepository.saveAndFlush(
                new Usuario("Operador D6", "operador.d6@agrosafe.com",
                        "hash-qualquer", Perfil.OPERADOR));

        talhao = talhaoRepository.saveAndFlush(
                new Talhao("D6-A1", new BigDecimal("8.00"), "Milho"));

        defensivo = defensivoRepository.saveAndFlush(
                new Defensivo("Produto D6", "Principio D6", 10));

        aplicacao = aplicacaoRepository.saveAndFlush(
                new Aplicacao(talhao, defensivo, operador,
                        DATA_APLICACAO, DATA_LIBERACAO));

        colheita = colheitaRepository.saveAndFlush(
                new Colheita(talhao, operador, DATA_COLHEITA, new BigDecimal("300.00")));
    }

    // ---------------------------------------------------------
    // D6-01 / D6-02: exclusão recusada com motivo e sem perda de registro
    // ---------------------------------------------------------

    @Test
    @DisplayName("D6-01: Exclusão de talhão recusada mantém aplicação e colheita")
    void exclusaoDeTalhaoRecusadaNaoPerdeRegistros() throws Exception {

        mockMvc.perform(delete("/talhoes/{id}", talhao.getId()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value(containsString("D6-A1")))
                .andExpect(jsonPath("$.detail").value(containsString("histórico")));

        entityManager.flush();
        entityManager.clear();

        assertThat(talhaoRepository.existsById(talhao.getId())).isTrue();
        assertThat(aplicacaoRepository.existsById(aplicacao.getId())).isTrue();
        assertThat(colheitaRepository.existsById(colheita.getId())).isTrue();
    }

    @Test
    @DisplayName("D6-02: Exclusão de defensivo recusada mantém a aplicação")
    void exclusaoDeDefensivoRecusadaNaoPerdeRegistros() throws Exception {

        mockMvc.perform(delete("/defensivos/{id}", defensivo.getId()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value(containsString("Produto D6")))
                .andExpect(jsonPath("$.detail").value(containsString("histórico")));

        entityManager.flush();
        entityManager.clear();

        assertThat(defensivoRepository.existsById(defensivo.getId())).isTrue();
        assertThat(aplicacaoRepository.existsById(aplicacao.getId())).isTrue();
    }

    // ---------------------------------------------------------
    // D6-03: histórico depois de mudanças cadastrais
    // ---------------------------------------------------------

    @Test
    @DisplayName("D6-03: Histórico íntegro após editar talhão e defensivo")
    void historicoAposEditarTalhaoEDefensivo() throws Exception {

        mockMvc.perform(put("/talhoes/{id}", talhao.getId())
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"codigo": "D6-RENOMEADO", "hectares": 20.00, "cultura": "Soja"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(put("/defensivos/{id}", defensivo.getId())
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"nomeComercial": "Produto D6 Novo",
                                 "principioAtivo": "Outro principio",
                                 "diasCarencia": 45}
                                """))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                // 100% com usuário associado.
                .andExpect(jsonPath("$[*].autorRegistro", everyItem(notNullValue())))
                .andExpect(jsonPath("$[*].autorRegistro", everyItem(
                        org.hamcrest.Matchers.is("Operador D6"))))
                // Data de liberação calculada permanece gravada (10 dias, não 45).
                .andExpect(jsonPath("$[?(@.tipo == 'APLICACAO')].dataLiberacaoCalculada",
                        hasItem(DATA_LIBERACAO.toString())))
                .andExpect(jsonPath("$[?(@.tipo == 'COLHEITA')].quantidade",
                        hasItem(300.0)));

        Aplicacao depois = aplicacaoRepository.findById(aplicacao.getId()).orElseThrow();
        assertThat(depois.getDataLiberacaoCalculada()).isEqualTo(DATA_LIBERACAO);
        assertThat(depois.getUsuario().getId()).isEqualTo(operador.getId());

        Colheita colheitaDepois = colheitaRepository.findById(colheita.getId()).orElseThrow();
        assertThat(colheitaDepois.getUsuario().getId()).isEqualTo(operador.getId());
    }

    // ---------------------------------------------------------
    // D6-04: usuário desativado continua associado aos registros
    // ---------------------------------------------------------

    @Test
    @DisplayName("D6-04: Registros continuam com o usuário após desativação")
    void historicoAposDesativarUsuario() throws Exception {

        Usuario gerenciado = usuarioRepository.findById(operador.getId()).orElseThrow();
        gerenciado.desativar();
        usuarioRepository.saveAndFlush(gerenciado);

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].autorRegistro", everyItem(
                        org.hamcrest.Matchers.is("Operador D6"))));

        assertThat(usuarioRepository.findById(operador.getId()).orElseThrow().isAtivo())
                .isFalse();
        assertThat(aplicacaoRepository.findById(aplicacao.getId()).orElseThrow()
                .getUsuario().getId()).isEqualTo(operador.getId());
    }

    // ---------------------------------------------------------
    // D6-05: consulta repetida devolve sempre o mesmo histórico
    // ---------------------------------------------------------

    @Test
    @DisplayName("D6-05: Consultar o histórico não altera nenhum registro")
    void consultarHistoricoEhIdempotente() throws Exception {

        // Limpa o cache antes da 1ª consulta: assim as duas leituras vêm do banco
        // (o banco guarda microssegundos; a entidade em memória teria nanossegundos).
        entityManager.flush();
        entityManager.clear();

        String primeira = mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        entityManager.flush();
        entityManager.clear();

        String segunda = mockMvc.perform(get("/talhoes/{id}/historico", talhao.getId()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(segunda).isEqualTo(primeira);
        assertThat(aplicacaoRepository.buscarHistoricoPorTalhao(talhao.getId())).hasSize(1);
        assertThat(colheitaRepository.findByTalhaoId(talhao.getId())).hasSize(1);
    }
}