
package br.com.agrosafe.backend.lote;

import br.com.agrosafe.backend.lote.dto.AplicacaoDoLoteResponse;
import br.com.agrosafe.backend.lote.dto.LoteDetalheResponse;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * US-37: geração do relatório de rastreabilidade em PDF.
 *
 * Reutiliza a consulta da US-34 e a situação do lote
 * implementada na US-36.
 */
@Service
public class LoteRelatorioService {

    private static final ZoneId FUSO =
            ZoneId.of("America/Fortaleza");

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static final float MARGEM = 50;
    private static final float TAMANHO_TEXTO = 11;
    private static final float ESPACAMENTO = 16;

    private final LoteService loteService;
    private final UsuarioRepository usuarioRepository;

    public LoteRelatorioService(
            LoteService loteService,
            UsuarioRepository usuarioRepository) {

        this.loteService = loteService;
        this.usuarioRepository = usuarioRepository;
    }

    public byte[] gerar(String codigo, String emailUsuario) {

        LoteDetalheResponse lote = loteService.consultar(codigo);

        Usuario usuario = usuarioRepository
                .findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuário não encontrado.")
                );

        LocalDateTime emissao = LocalDateTime.now(FUSO);

        try (PDDocument documento = new PDDocument();
             ByteArrayOutputStream saida =
                     new ByteArrayOutputStream()) {

            documento.getDocumentInformation()
                    .setTitle(
                            "Relatório de rastreabilidade - "
                                    + lote.codigo()
                    );

            documento.getDocumentInformation()
                    .setAuthor(usuario.getNome());

            try (EscritorPdf escritor = new EscritorPdf(documento)) {

                escritor.titulo("AgroSafe");

                escritor.titulo(
                        "Relatório de rastreabilidade"
                );

                escritor.espaco();

                escritor.secao("1. Identificação do lote");

                escritor.linha("Código do lote: " + lote.codigo());

                escritor.linha(
                        "Situação: "
                                + (lote.cancelado()
                                ? "CANCELADO"
                                : "ATIVO")
                );

                if (lote.cancelado()) {
                    escritor.linha(
                            "Motivo do cancelamento: "
                                    + lote.motivoCancelamento()
                    );
                }

                escritor.espaco();

                escritor.secao("2. Dados do talhão e da colheita");

                escritor.linha(
                        "Talhão: " + lote.talhaoCodigo()
                );

                escritor.linha(
                        "Identificação da colheita: "
                                + lote.colheitaId()
                );

                escritor.linha(
                        "Data da colheita: "
                                + formatarData(lote.dataColheita())
                );

                escritor.linha(
                        "Quantidade: "
                                + lote.quantidade().toPlainString()
                );

                escritor.espaco();

                escritor.secao("3. Aplicações anteriores à colheita");

                escreverAplicacoes(
                        escritor,
                        lote.aplicacoes(),
                        false
                );

                escritor.espaco();

                escritor.secao("4. Aplicações canceladas");

                escreverAplicacoes(
                        escritor,
                        lote.aplicacoesCanceladas(),
                        true
                );

                escritor.espaco();

                escritor.secao("5. Dados da emissão");

                escritor.linha(
                        "Emitido por: " + usuario.getNome()
                );

                escritor.linha(
                        "E-mail do emissor: "
                                + usuario.getEmail()
                );

                escritor.linha(
                        "Data e hora de emissão: "
                                + emissao.format(FORMATO_DATA_HORA)
                );

                escritor.linha(
                        "Fuso horário: America/Fortaleza"
                );
            }

            documento.save(saida);

            return saida.toByteArray();

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Não foi possível gerar o relatório do lote.",
                    e
            );
        }
    }

    private void escreverAplicacoes(
            EscritorPdf escritor,
            List<AplicacaoDoLoteResponse> aplicacoes,
            boolean canceladas) throws IOException {

        if (aplicacoes.isEmpty()) {

            escritor.linha(
                    canceladas
                            ? "Nenhuma aplicação cancelada."
                            : "Não há aplicações anteriores a esta colheita."
            );

            return;
        }

        int numero = 1;

        for (AplicacaoDoLoteResponse aplicacao : aplicacoes) {

            escritor.linha(
                    numero + ". Defensivo: "
                            + aplicacao.defensivo()
            );

            escritor.linha(
                    "Princípio ativo: "
                            + aplicacao.principioAtivo()
            );

            escritor.linha(
                    "Data da aplicação: "
                            + formatarData(aplicacao.dataAplicacao())
            );

            escritor.linha(
                    "Data de liberação: "
                            + formatarData(aplicacao.dataLiberacao())
            );

            if (canceladas) {

                escritor.linha("Situação: CANCELADA");

                escritor.linha(
                        "Motivo do cancelamento: "
                                + aplicacao.motivoCancelamento()
                );
            }

            escritor.espaco();

            numero++;
        }
    }

    private static String formatarData(LocalDate data) {
        return data.format(FORMATO_DATA);
    }

    /**
     * Responsável pela escrita, quebra de linhas e
     * paginação automática do relatório.
     */
    private static class EscritorPdf implements AutoCloseable {

        private final PDDocument documento;

        private final PDFont normal = new PDType1Font(
                Standard14Fonts.FontName.HELVETICA
        );

        private final PDFont negrito = new PDType1Font(
                Standard14Fonts.FontName.HELVETICA_BOLD
        );

        private PDPageContentStream conteudo;

        private float posicaoY;
        private int numeroPagina = 0;

        EscritorPdf(PDDocument documento) throws IOException {
            this.documento = documento;
            novaPagina();
        }

        private void novaPagina() throws IOException {

            if (conteudo != null) {
                conteudo.close();
            }

            PDPage pagina = new PDPage(PDRectangle.A4);

            documento.addPage(pagina);

            conteudo = new PDPageContentStream(
                    documento,
                    pagina
            );

            numeroPagina++;

            posicaoY = pagina.getMediaBox().getHeight() - MARGEM;

            escrever(
                    "AgroSafe | Página " + numeroPagina,
                    normal,
                    9,
                    0.35f,
                    0.35f,
                    0.35f
            );

            espaco();
        }

        void titulo(String texto) throws IOException {

            escrever(
                    texto,
                    negrito,
                    18,
                    0.15f,
                    0.40f,
                    0.25f
            );
        }

        void secao(String texto) throws IOException {

            // Evita deixar um título isolado no final da página.
            if (posicaoY < MARGEM + 2 * ESPACAMENTO + 8) {
                novaPagina();
            }

            escrever(
                    texto,
                    negrito,
                    13,
                    0.15f,
                    0.40f,
                    0.25f
            );
        }

        void linha(String texto) throws IOException {

            escrever(
                    texto,
                    normal,
                    TAMANHO_TEXTO,
                    0,
                    0,
                    0
            );
        }

        void espaco() {
            posicaoY -= 8;
        }

        private void escrever(
                String texto,
                PDFont fonte,
                float tamanho,
                float vermelho,
                float verde,
                float azul) throws IOException {

            String restante = texto
                    .replaceAll("\\s+", " ")
                    .strip();

            float larguraDisponivel =
                    PDRectangle.A4.getWidth() - 2 * MARGEM;

            while (!restante.isEmpty()) {

                int fim = restante.length();

                while (fim > 1
                        && largura(
                        restante.substring(0, fim),
                        fonte,
                        tamanho
                ) > larguraDisponivel) {

                    fim--;
                }

                if (fim < restante.length()) {

                    int ultimoEspaco = restante.lastIndexOf(
                            ' ',
                            fim - 1
                    );

                    if (ultimoEspaco > 0) {
                        fim = ultimoEspaco;
                    }
                }

                String linha = restante
                        .substring(0, fim)
                        .strip();

                escreverLinha(
                        linha,
                        fonte,
                        tamanho,
                        vermelho,
                        verde,
                        azul
                );

                restante = restante.substring(fim).strip();
            }
        }

        private float largura(
                String texto,
                PDFont fonte,
                float tamanho) throws IOException {

            return fonte.getStringWidth(texto)
                    / 1000 * tamanho;
        }

        private void escreverLinha(
                String texto,
                PDFont fonte,
                float tamanho,
                float vermelho,
                float verde,
                float azul) throws IOException {

            if (posicaoY < MARGEM) {
                novaPagina();
            }

            conteudo.beginText();

            conteudo.setFont(fonte, tamanho);

            conteudo.setNonStrokingColor(
                    vermelho,
                    verde,
                    azul
            );

            conteudo.newLineAtOffset(MARGEM, posicaoY);

            conteudo.showText(texto);

            conteudo.endText();

            posicaoY -= Math.max(
                    ESPACAMENTO,
                    tamanho + 5
            );
        }

        @Override
        public void close() throws IOException {

            if (conteudo != null) {
                conteudo.close();
            }
        }
    }
}
