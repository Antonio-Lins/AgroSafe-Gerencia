
package br.com.agrosafe.backend.controller;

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

import jakarta.persistence.EntityManager;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class LoteRelatorioIntegracaoTest {

    private static final String CODIGO = "L-US37-001";

    private static final String EMAIL_GESTOR =
            "gestor@agrosafe.com";

    private static final LocalDate DATA_COLHEITA =
            LocalDate.of(2026, 10, 20);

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

    private Colheita colheita;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        gestor = usuarioRepository
                .findByEmailIgnoreCase(EMAIL_GESTOR)
                .orElseThrow();

        talhao = talhaoRepository.saveAndFlush(
                new Talhao(
                        "US37-A",
                        new BigDecimal("10"),
                        "Soja"
                )
        );

        colheita = colheitaRepository.saveAndFlush(
                new Colheita(
                        talhao,
                        gestor,
                        DATA_COLHEITA,
                        new BigDecimal("500")
                )
        );

        loteRepository.saveAndFlush(
                new Lote(CODIGO, colheita, talhao)
        );

        salvarAplicacao(
                "Produto Anterior",
                LocalDate.of(2026, 10, 5),
                false
        );

        salvarAplicacao(
                "Produto Cancelado",
                LocalDate.of(2026, 10, 2),
                true
        );

        salvarAplicacao(
                "Produto Posterior",
                LocalDate.of(2026, 10, 21),
                false
        );
    }

    private void salvarAplicacao(
            String nome,
            LocalDate data,
            boolean cancelada) {

        Defensivo defensivo =
                defensivoRepository.saveAndFlush(
                        new Defensivo(
                                nome,
                                "Princípio ativo teste",
                                10
                        )
                );

        Aplicacao aplicacao = new Aplicacao(
                talhao,
                defensivo,
                gestor,
                data,
                defensivo.calcularDataLiberacao(data)
        );

        if (cancelada) {

            aplicacao.cancelar(
                    "Aplicação registrada por engano",
                    gestor,
                    LocalDateTime.of(
                            2026, 10, 3, 10, 0
                    )
            );
        }

        aplicacaoRepository.saveAndFlush(aplicacao);
    }

    private String extrairTexto(MvcResult resultado)
            throws Exception {

        byte[] pdf = resultado.getResponse()
                .getContentAsByteArray();

        assertThat(pdf).isNotEmpty();

        try (PDDocument documento = Loader.loadPDF(pdf)) {

            return new PDFTextStripper().getText(documento);
        }
    }

    @Test
    @WithMockUser(
            username = EMAIL_GESTOR,
            roles = "GESTOR"
    )
    @DisplayName("US-37: exportar PDF com os dados de rastreabilidade")
    void exportarRelatorio() throws Exception {

        MvcResult resultado =
                mockMvc.perform(
                                get(
                                        "/lotes/{codigo}/relatorio",
                                        CODIGO
                                )
                        )
                        .andExpect(status().isOk())
                        .andExpect(content().contentType(
                                MediaType.APPLICATION_PDF
                        ))
                        .andExpect(header().string(
                                HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"agrosafe-lote-"
                                        + CODIGO + ".pdf\""
                        ))
                        .andExpect(header().string(
                                HttpHeaders.CACHE_CONTROL,
                                "no-store"
                        ))
                        .andReturn();

        String texto = extrairTexto(resultado);

        String hoje = LocalDate.now(
                ZoneId.of("America/Fortaleza")
        ).format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")
        );

        assertThat(texto).contains(
                CODIGO,
                "Situação: ATIVO",
                "Talhão: US37-A",
                "20/10/2026",
                "Quantidade: 500",
                "Produto Anterior",
                "Produto Cancelado",
                "Aplicação registrada por engano",
                gestor.getNome(),
                EMAIL_GESTOR,
                "Data e hora de emissão: " + hoje
        );

        assertThat(texto)
                .doesNotContain("Produto Posterior");
    }

    @Test
    @WithMockUser(
            username = EMAIL_GESTOR,
            roles = "GESTOR"
    )
    @DisplayName("US-37: exportar lote cancelado")
    void exportarLoteCancelado() throws Exception {

        colheita.cancelar(
                "Colheita incorreta",
                gestor,
                LocalDateTime.of(
                        2026, 10, 25, 10, 0
                )
        );

        colheitaRepository.saveAndFlush(colheita);

        entityManager.clear();

        MvcResult resultado = mockMvc.perform(
                        get(
                                "/lotes/{codigo}/relatorio",
                                CODIGO
                        )
                )
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        MediaType.APPLICATION_PDF
                ))
                .andReturn();

        String texto = extrairTexto(resultado);

        assertThat(texto).contains(
                CODIGO,
                "Situação: CANCELADO",
                "Colheita incorreta",
                "Produto Anterior",
                "Talhão: US37-A"
        );
    }

    @Test
    @WithMockUser(
            username = EMAIL_GESTOR,
            roles = "GESTOR"
    )
    @DisplayName("US-37: exportar lote inexistente retorna 404")
    void loteInexistente() throws Exception {

        mockMvc.perform(
                        get(
                                "/lotes/{codigo}/relatorio",
                                "LOTE-INEXISTENTE"
                        )
                )
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("US-37: impedir exportação sem autenticação")
    void semAutenticacao() throws Exception {

        mockMvc.perform(
                        get(
                                "/lotes/{codigo}/relatorio",
                                CODIGO
                        )
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(
            username = "operador@agrosafe.com",
            roles = "OPERADOR"
    )
    @DisplayName("US-37: impedir exportação pelo Operador")
    void operadorNaoPodeExportar() throws Exception {

        mockMvc.perform(
                        get(
                                "/lotes/{codigo}/relatorio",
                                CODIGO
                        )
                )
                .andExpect(status().isForbidden());
    }
}

