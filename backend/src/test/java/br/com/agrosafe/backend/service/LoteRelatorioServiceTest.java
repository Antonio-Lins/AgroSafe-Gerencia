
package br.com.agrosafe.backend.service;

import br.com.agrosafe.backend.lote.LoteRelatorioService;
import br.com.agrosafe.backend.lote.LoteService;
import br.com.agrosafe.backend.lote.dto.AplicacaoDoLoteResponse;
import br.com.agrosafe.backend.lote.dto.LoteDetalheResponse;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.usuario.Perfil;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoteRelatorioServiceTest {

    private static final String CODIGO = "L-US37-TESTE";

    private static final String EMAIL =
            "gestor@agrosafe.com";

    private static final LocalDate DATA_COLHEITA =
            LocalDate.of(2026, 10, 20);

    @Mock
    private LoteService loteService;

    @Mock
    private UsuarioRepository usuarioRepository;

    private LoteRelatorioService service;

    @BeforeEach
    void setUp() {

        service = new LoteRelatorioService(
                loteService,
                usuarioRepository
        );
    }

    private void prepararUsuario() {

        Usuario usuario = new Usuario(
                "Gestor Teste",
                EMAIL,
                "hash-ficticio",
                Perfil.GESTOR
        );

        when(usuarioRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.of(usuario));
    }

    private LoteDetalheResponse criarLote(
            boolean cancelado,
            List<AplicacaoDoLoteResponse> aplicacoes,
            List<AplicacaoDoLoteResponse> canceladas) {

        return new LoteDetalheResponse(
                1L,
                CODIGO,
                2L,
                3L,
                "A1",
                DATA_COLHEITA,
                new BigDecimal("500"),
                cancelado,
                cancelado ? "Registro incorreto" : null,
                aplicacoes,
                canceladas,
                aplicacoes.isEmpty()
                        ? "Não há aplicações anteriores a esta colheita."
                        : null
        );
    }

    private AplicacaoDoLoteResponse criarAplicacao(
            long id,
            String nome,
            boolean cancelada) {

        return new AplicacaoDoLoteResponse(
                id,
                nome,
                "Princípio ativo teste",
                LocalDate.of(2026, 10, 5),
                LocalDate.of(2026, 10, 15),
                cancelada,
                cancelada ? "Aplicação incorreta" : null
        );
    }

    private String extrairTexto(byte[] pdf) throws Exception {

        try (PDDocument documento = Loader.loadPDF(pdf)) {

            return new PDFTextStripper().getText(documento);
        }
    }

    @Test
    void gerar_loteAtivo_contemDadosEEmissor() throws Exception {

        prepararUsuario();

        when(loteService.consultar(CODIGO))
                .thenReturn(criarLote(
                        false,
                        List.of(
                                criarAplicacao(
                                        1L,
                                        "Produto A",
                                        false
                                )
                        ),
                        List.of()
                ));

        byte[] pdf = service.gerar(CODIGO, EMAIL);

        assertThat(pdf).isNotEmpty();

        String texto = extrairTexto(pdf);

        assertThat(texto).contains(
                "Relatório de rastreabilidade",
                CODIGO,
                "Situação: ATIVO",
                "Talhão: A1",
                "20/10/2026",
                "Quantidade: 500",
                "Produto A",
                "Princípio ativo teste",
                "05/10/2026",
                "15/10/2026",
                "Gestor Teste",
                EMAIL,
                "Data e hora de emissão:"
        );

        verify(loteService, times(1)).consultar(CODIGO);
    }

    @Test
    void gerar_loteCancelado_contemSituacaoEMotivo()
            throws Exception {

        prepararUsuario();

        when(loteService.consultar(CODIGO))
                .thenReturn(criarLote(
                        true,
                        List.of(),
                        List.of()
                ));

        String texto = extrairTexto(
                service.gerar(CODIGO, EMAIL)
        );

        assertThat(texto).contains(
                CODIGO,
                "Situação: CANCELADO",
                "Registro incorreto",
                "Talhão: A1",
                "20/10/2026"
        );
    }

    @Test
    void gerar_semAplicacoes_exibeMensagem()
            throws Exception {

        prepararUsuario();

        when(loteService.consultar(CODIGO))
                .thenReturn(criarLote(
                        false,
                        List.of(),
                        List.of()
                ));

        String texto = extrairTexto(
                service.gerar(CODIGO, EMAIL)
        );

        assertThat(texto).contains(
                "Não há aplicações anteriores a esta colheita.",
                "Nenhuma aplicação cancelada."
        );
    }

    @Test
    void gerar_aplicacoesCanceladas_ficamSeparadas()
            throws Exception {

        prepararUsuario();

        when(loteService.consultar(CODIGO))
                .thenReturn(criarLote(
                        false,
                        List.of(
                                criarAplicacao(
                                        1L,
                                        "Produto Ativo",
                                        false
                                )
                        ),
                        List.of(
                                criarAplicacao(
                                        2L,
                                        "Produto Cancelado",
                                        true
                                )
                        )
                ));

        String texto = extrairTexto(
                service.gerar(CODIGO, EMAIL)
        );

        assertThat(texto).contains(
                "Produto Ativo",
                "Produto Cancelado",
                "Situação: CANCELADA",
                "Aplicação incorreta"
        );

        int inicioSecaoCanceladas =
                texto.indexOf("4. Aplicações canceladas");

        assertThat(inicioSecaoCanceladas).isPositive();

        assertThat(texto.indexOf("Produto Ativo"))
                .isLessThan(inicioSecaoCanceladas);

        assertThat(texto.indexOf("Produto Cancelado"))
                .isGreaterThan(inicioSecaoCanceladas);
    }

    @Test
    void gerar_loteInexistente_lancaExcecao() {

        when(loteService.consultar(CODIGO))
                .thenThrow(new ResourceNotFoundException(
                        "Lote não encontrado."
                ));

        assertThatThrownBy(() ->
                service.gerar(CODIGO, EMAIL))
                .isInstanceOf(
                        ResourceNotFoundException.class
                )
                .hasMessage("Lote não encontrado.");

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void gerar_usuarioInexistente_lancaExcecao() {

        when(loteService.consultar(CODIGO))
                .thenReturn(criarLote(
                        false,
                        List.of(),
                        List.of()
                ));

        when(usuarioRepository.findByEmailIgnoreCase(EMAIL))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                service.gerar(CODIGO, EMAIL))
                .isInstanceOf(
                        ResourceNotFoundException.class
                )
                .hasMessage("Usuário não encontrado.");
    }

    @Test
    void gerar_muitasAplicacoes_criaNovasPaginas()
            throws Exception {

        prepararUsuario();

        List<AplicacaoDoLoteResponse> aplicacoes =
                IntStream.rangeClosed(1, 60)
                        .mapToObj(numero ->
                                criarAplicacao(
                                        numero,
                                        "Produto " + numero,
                                        false
                                ))
                        .toList();

        when(loteService.consultar(CODIGO))
                .thenReturn(criarLote(
                        false,
                        aplicacoes,
                        List.of()
                ));

        byte[] pdf = service.gerar(CODIGO, EMAIL);

        try (PDDocument documento = Loader.loadPDF(pdf)) {

            assertThat(documento.getNumberOfPages())
                    .isGreaterThan(1);

            String texto =
                    new PDFTextStripper().getText(documento);

            for (int numero = 1; numero <= 60; numero++) {

                assertThat(texto).contains(
                        numero + ". Defensivo: Produto " + numero
                );
            }

            assertThat(texto).contains(
                    "Produto 60",
                    "Gestor Teste",
                    "Data e hora de emissão:"
            );
        }
    }

    @Test
    void gerar_motivoExtenso_preservaConteudo()
            throws Exception {

        prepararUsuario();

        String motivo =
                "Colheita registrada incorretamente. ".repeat(20)
                        + "FIM-DO-MOTIVO";

        LoteDetalheResponse lote =
                new LoteDetalheResponse(
                        1L,
                        CODIGO,
                        2L,
                        3L,
                        "A1",
                        DATA_COLHEITA,
                        new BigDecimal("500"),
                        true,
                        motivo,
                        List.of(),
                        List.of(),
                        null
                );

        when(loteService.consultar(CODIGO))
                .thenReturn(lote);

        String texto = extrairTexto(
                service.gerar(CODIGO, EMAIL)
        );

        assertThat(texto.replaceAll("\\s+", " "))
                .contains(motivo);
    }
}

