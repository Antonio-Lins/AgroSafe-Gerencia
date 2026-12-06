package br.com.agrosafe.backend.controller;

import  br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.defensivo.DefensivoRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * RD-03 - Validação das regras de negócio diretamente pela API.
 *
 * Verifica que dados inválidos são rejeitados pelo backend,
 * independentemente das validações do frontend, e que nenhuma
 * alteração indevida é realizada no banco de dados.
 */
@SpringBootTest
@Transactional
@WithMockUser(roles = "GESTOR")
class ValidacaoCadastrosIntegracaoTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private DefensivoRepository defensivoRepository;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @Autowired
    private EntityManager entityManager;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    // ---------------------------------------------------------
    // RD-03: Validação da carência dos defensivos
    // ---------------------------------------------------------

    @ParameterizedTest(name = "Carência inválida: {0}")
    @NullSource
    @ValueSource(ints = {0, -1})
    @DisplayName("RD03-01 a RD03-03: Cadastro com carência inválida")
    void criarDefensivoComCarenciaInvalida(Integer carencia)
            throws Exception {

        long quantidadeAntes = defensivoRepository.count();

        String json = criarJsonDefensivo(
                "Produto RD03",
                "Principio ativo RD03",
                carencia
        );

        mockMvc.perform(post("/defensivos")
                        .contentType(APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.diasCarencia").exists());

        entityManager.flush();
        entityManager.clear();

        assertThat(defensivoRepository.count())
                .isEqualTo(quantidadeAntes);
    }

    @ParameterizedTest(name = "Nova carência inválida: {0}")
    @NullSource
    @ValueSource(ints = {0, -1})
    @DisplayName("RD03-04 a RD03-06: Edição com carência inválida")
    void editarDefensivoComCarenciaInvalida(Integer carencia)
            throws Exception {

        Defensivo defensivo = defensivoRepository.saveAndFlush(
                new Defensivo("Produto A", "Glifosato", 15)
        );

        Long id = defensivo.getId();

        String json = criarJsonDefensivo(
                "Produto Alterado",
                "Atrazina",
                carencia
        );

        mockMvc.perform(put("/defensivos/" + id)
                        .contentType(APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.diasCarencia").exists());

        entityManager.flush();
        entityManager.clear();

        Defensivo depois = defensivoRepository.findById(id)
                .orElseThrow();

        assertThat(depois.getNomeComercial())
                .isEqualTo("Produto A");

        assertThat(depois.getPrincipioAtivo())
                .isEqualTo("Glifosato");

        assertThat(depois.getDiasCarencia())
                .isEqualTo(15);
    }

    // ---------------------------------------------------------
    // RD-03: Validação de códigos duplicados dos talhões
    // ---------------------------------------------------------

    @Test
    @DisplayName("RD03-07: Cadastro de talhão com código duplicado")
    void criarTalhaoComCodigoDuplicado() throws Exception {

        Talhao talhao = talhaoRepository.saveAndFlush(
                new Talhao(
                        "RD03-A1",
                        new BigDecimal("12.00"),
                        "Soja"
                )
        );

        Long id = talhao.getId();
        long quantidadeAntes = talhaoRepository.count();

        String json = """
                {
                    "codigo": "RD03-A1",
                    "hectares": 30,
                    "cultura": "Milho"
                }
                """;

        mockMvc.perform(post("/talhoes")
                        .contentType(APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail")
                        .value("O código \"RD03-A1\" já está em uso."));

        entityManager.flush();
        entityManager.clear();

        assertThat(talhaoRepository.count())
                .isEqualTo(quantidadeAntes);

        Talhao depois = talhaoRepository.findById(id)
                .orElseThrow();

        assertThat(depois.getCodigo())
                .isEqualTo("RD03-A1");

        assertThat(depois.getHectares())
                .isEqualByComparingTo("12.00");

        assertThat(depois.getCultura())
                .isEqualTo("Soja");
    }

    @Test
    @DisplayName("RD03-08: Edição de talhão para código duplicado")
    void editarTalhaoComCodigoDuplicado() throws Exception {

        Talhao talhaoA = talhaoRepository.saveAndFlush(
                new Talhao(
                        "RD03-A1",
                        new BigDecimal("12.00"),
                        "Soja"
                )
        );

        Talhao talhaoB = talhaoRepository.saveAndFlush(
                new Talhao(
                        "RD03-B1",
                        new BigDecimal("20.00"),
                        "Feijao"
                )
        );

        Long idA = talhaoA.getId();
        Long idB = talhaoB.getId();

        String json = """
                {
                    "codigo": "RD03-B1",
                    "hectares": 30,
                    "cultura": "Milho"
                }
                """;

        mockMvc.perform(put("/talhoes/" + idA)
                        .contentType(APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail")
                        .value("O código \"RD03-B1\" já está em uso."));

        entityManager.flush();
        entityManager.clear();

        Talhao depoisA = talhaoRepository.findById(idA)
                .orElseThrow();

        Talhao depoisB = talhaoRepository.findById(idB)
                .orElseThrow();

        assertThat(depoisA.getCodigo())
                .isEqualTo("RD03-A1");

        assertThat(depoisA.getHectares())
                .isEqualByComparingTo("12.00");

        assertThat(depoisA.getCultura())
                .isEqualTo("Soja");

        assertThat(depoisB.getCodigo())
                .isEqualTo("RD03-B1");

        assertThat(depoisB.getHectares())
                .isEqualByComparingTo("20.00");

        assertThat(depoisB.getCultura())
                .isEqualTo("Feijao");
    }

    // ---------------------------------------------------------
    // Métodos auxiliares
    // ---------------------------------------------------------

    private String criarJsonDefensivo(
            String nome,
            String principioAtivo,
            Integer carencia) {

        if (carencia == null) {
            return """
                    {
                        "nomeComercial": "%s",
                        "principioAtivo": "%s"
                    }
                    """.formatted(nome, principioAtivo);
        }

        return """
                {
                    "nomeComercial": "%s",
                    "principioAtivo": "%s",
                    "diasCarencia": %d
                }
                """.formatted(nome, principioAtivo, carencia);
    }
}

