
package br.com.agrosafe.backend.controller;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.lote.Lote;
import br.com.agrosafe.backend.lote.LoteRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.EntityManager;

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

/** US-35: listagem de lotes por talhão e período. */
@SpringBootTest
@Transactional
class LoteListagemIntegracaoTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TalhaoRepository talhaoRepository;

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

    private Talhao talhaoA;
    private Talhao talhaoB;
    private Talhao talhaoVazio;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        gestor = usuarioRepository
                .findByEmailIgnoreCase("gestor@agrosafe.com")
                .orElseThrow();

        talhaoA = talhaoRepository.saveAndFlush(
                new Talhao(
                        "US35-A",
                        new BigDecimal("10"),
                        "Soja"
                )
        );

        talhaoB = talhaoRepository.saveAndFlush(
                new Talhao(
                        "US35-B",
                        new BigDecimal("20"),
                        "Milho"
                )
        );

        talhaoVazio = talhaoRepository.saveAndFlush(
                new Talhao(
                        "US35-VAZIO",
                        new BigDecimal("5"),
                        "Soja"
                )
        );

        criarLote(
                talhaoA,
                "L-US35-001",
                LocalDate.of(2026, 10, 10),
                "100",
                false
        );

        criarLote(
                talhaoA,
                "L-US35-002",
                LocalDate.of(2026, 10, 15),
                "200",
                true
        );

        criarLote(
                talhaoA,
                "L-US35-003",
                LocalDate.of(2026, 10, 20),
                "300",
                false
        );

        criarLote(
                talhaoB,
                "L-US35-004",
                LocalDate.of(2026, 10, 15),
                "400",
                false
        );

        entityManager.flush();
        entityManager.clear();
    }

    private void criarLote(
            Talhao talhao,
            String codigo,
            LocalDate data,
            String quantidade,
            boolean cancelado) {

        Colheita colheita = new Colheita(
                talhao,
                gestor,
                data,
                new BigDecimal(quantidade)
        );

        if (cancelado) {
            colheita.cancelar(
                    "Colheita registrada por engano",
                    gestor,
                    LocalDateTime.of(2026, 10, 25, 10, 0)
            );
        }

        colheita = colheitaRepository.saveAndFlush(colheita);

        loteRepository.saveAndFlush(
                new Lote(codigo, colheita, talhao)
        );
    }

    @Test
    @WithMockUser(
            username = "operador@agrosafe.com",
            roles = "OPERADOR"
    )
    @DisplayName("US-35: listar lotes do talhão, incluindo cancelados")
    void listarLotesDoTalhao() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].codigo")
                        .value("L-US35-003"))
                .andExpect(jsonPath("$[0].talhaoCodigo")
                        .value("US35-A"))
                .andExpect(jsonPath("$[0].dataColheita")
                        .value("2026-10-20"))
                .andExpect(jsonPath("$[0].quantidade")
                        .value(300))
                .andExpect(jsonPath("$[0].cancelado")
                        .value(false))
                .andExpect(jsonPath("$[1].codigo")
                        .value("L-US35-002"))
                .andExpect(jsonPath("$[1].cancelado")
                        .value(true))
                .andExpect(jsonPath("$[2].codigo")
                        .value("L-US35-001"))
                .andExpect(jsonPath("$[0].aplicacoes")
                        .doesNotExist());
    }

    @Test
    @WithMockUser(
            username = "gestor@agrosafe.com",
            roles = "GESTOR"
    )
    @DisplayName("US-35: filtrar por período inclusivo")
    void filtrarPorPeriodo() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString())
                        .param("dataInicial", "2026-10-15")
                        .param("dataFinal", "2026-10-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigo")
                        .value("L-US35-003"))
                .andExpect(jsonPath("$[1].codigo")
                        .value("L-US35-002"))
                .andExpect(jsonPath("$[1].cancelado")
                        .value(true));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: filtrar por um único dia")
    void filtrarPorUmDia() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString())
                        .param("dataInicial", "2026-10-15")
                        .param("dataFinal", "2026-10-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo")
                        .value("L-US35-002"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: filtrar somente pela data inicial")
    void filtrarSomenteDataInicial() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString())
                        .param("dataInicial", "2026-10-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigo")
                        .value("L-US35-003"))
                .andExpect(jsonPath("$[1].codigo")
                        .value("L-US35-002"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: filtrar somente pela data final")
    void filtrarSomenteDataFinal() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString())
                        .param("dataFinal", "2026-10-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].codigo")
                        .value("L-US35-002"))
                .andExpect(jsonPath("$[1].codigo")
                        .value("L-US35-001"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: não listar lotes de outros talhões")
    void naoListarLotesDeOutrosTalhoes() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoB.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo")
                        .value("L-US35-004"))
                .andExpect(jsonPath("$[0].talhaoCodigo")
                        .value("US35-B"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: talhão sem lotes retorna lista vazia")
    void talhaoSemLotes() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoVazio.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: período sem lotes retorna lista vazia")
    void periodoSemLotes() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString())
                        .param("dataInicial", "2026-11-01")
                        .param("dataFinal", "2026-11-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: rejeitar período inválido")
    void rejeitarPeriodoInvalido() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString())
                        .param("dataInicial", "2026-10-31")
                        .param("dataFinal", "2026-10-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value(
                                "Período inválido: a data inicial não pode ser posterior à data final."
                        ));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: talhão inexistente retorna 404")
    void talhaoInexistente() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId", "99999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value("Talhão não encontrado."));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: rejeitar data em formato inválido")
    void dataEmFormatoInvalido() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString())
                        .param("dataInicial", "15/10/2026"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("US-35: identificação do talhão é obrigatória")
    void talhaoIdObrigatorio() throws Exception {

        mockMvc.perform(get("/lotes"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("US-35: impedir acesso sem autenticação")
    void semAutenticacao() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "VISITANTE")
    @DisplayName("US-35: impedir acesso de perfil não autorizado")
    void perfilNaoAutorizado() throws Exception {

        mockMvc.perform(get("/lotes")
                        .param("talhaoId",
                                talhaoA.getId().toString()))
                .andExpect(status().isForbidden());
    }
}

