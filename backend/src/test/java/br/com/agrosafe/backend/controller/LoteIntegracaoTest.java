package br.com.agrosafe.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.lote.Lote;
import br.com.agrosafe.backend.lote.LoteRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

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

/** US-33: cada colheita aceita gera um lote identificado. */
@SpringBootTest
@Transactional
class LoteIntegracaoTest {

    private static final String USUARIO_DEMO = "operador@agrosafe.com";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @Autowired
    private ColheitaRepository colheitaRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private Clock clock;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    private LocalDate hoje() {
        return LocalDate.now(clock);
    }

    private Long salvarTalhao(String codigo, LocalDate liberacao) {
        Talhao talhao = new Talhao(codigo, new BigDecimal("12.0"), "Soja");
        talhao.setDataLiberacao(liberacao);
        return talhaoRepository.saveAndFlush(talhao).getId();
    }

    private String corpo(Long talhaoId) {
        return """
                {
                    "talhaoId": %d,
                    "dataColheita": "%s",
                    "quantidade": 500
                }
                """.formatted(talhaoId, hoje());
    }

    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("Colheita aceita gera um lote")
    void colheitaAceitaGeraLote() throws Exception {

        Long talhaoId = salvarTalhao("L33-A1", null);

        String resposta = mockMvc.perform(
                        post("/colheitas")
                                .contentType(APPLICATION_JSON)
                                .content(corpo(talhaoId))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loteCodigo").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(loteRepository.count()).isEqualTo(1);

        Lote lote = loteRepository.findAll().get(0);
        Colheita colheita = colheitaRepository.findAll().get(0);

        assertThat(lote.getCodigo()).isNotBlank();
        assertThat(lote.getColheita().getId()).isEqualTo(colheita.getId());
        assertThat(lote.getTalhao().getId()).isEqualTo(talhaoId);
        assertThat(resposta).contains(lote.getCodigo());
    }

    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("Colheita recusada não gera lote")
    void colheitaRecusadaNaoGeraLote() throws Exception {

        Long talhaoId = salvarTalhao("L33-A2", hoje().plusDays(5));

        mockMvc.perform(
                        post("/colheitas")
                                .contentType(APPLICATION_JSON)
                                .content(corpo(talhaoId))
                )
                .andExpect(status().isConflict());

        assertThat(colheitaRepository.count()).isZero();
        assertThat(loteRepository.count()).isZero();
    }

    @Test
    @WithMockUser(username = USUARIO_DEMO, roles = "OPERADOR")
    @DisplayName("Duas colheitas geram lotes com códigos diferentes")
    void lotesDistintos() throws Exception {

        Long talhaoId = salvarTalhao("L33-A3", null);

        for (int i = 0; i < 2; i++) {
            mockMvc.perform(
                            post("/colheitas")
                                    .contentType(APPLICATION_JSON)
                                    .content(corpo(talhaoId))
                    )
                    .andExpect(status().isCreated());
        }

        List<Lote> lotes = loteRepository.findAll();

        assertThat(lotes).hasSize(2);
        assertThat(lotes)
                .extracting(Lote::getCodigo)
                .doesNotHaveDuplicates();
    }
}
