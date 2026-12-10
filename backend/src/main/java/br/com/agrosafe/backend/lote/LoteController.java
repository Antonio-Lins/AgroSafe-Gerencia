package br.com.agrosafe.backend.lote;

import br.com.agrosafe.backend.lote.dto.LoteDetalheResponse;
import br.com.agrosafe.backend.lote.dto.LoteResumoResponse;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * US-34: consulta detalhada.
 * US-35: listagem por talhão e período.
 * US-37: exportação de relatório.
 */
@RestController
@RequestMapping("/lotes")
public class LoteController {

    private final LoteService service;

    private final LoteRelatorioService relatorioService;

    public LoteController(
            LoteService service,
            LoteRelatorioService relatorioService) {

        this.service = service;
        this.relatorioService = relatorioService;
    }

    // US-34 e US-36: consulta detalhada.
    @GetMapping("/{codigo}")
    @PreAuthorize("hasAnyRole('GESTOR','OPERADOR')")
    public LoteDetalheResponse consultar(
            @PathVariable String codigo) {

        return service.consultar(codigo);
    }

    // US-35: listagem por talhão e período.
    @GetMapping
    @PreAuthorize("hasAnyRole('GESTOR','OPERADOR')")
    public List<LoteResumoResponse> listar(
            @RequestParam Long talhaoId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataInicial,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dataFinal) {

        return service.listar(
                talhaoId,
                dataInicial,
                dataFinal
        );
    }

    // US-37: exportação de relatório de rastreabilidade.
    @GetMapping(
            value = "/{codigo}/relatorio",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    @PreAuthorize("hasRole('GESTOR')")
    public ResponseEntity<byte[]> exportarRelatorio(
            @PathVariable String codigo,
            Authentication authentication) {

        byte[] pdf = relatorioService.gerar(
                codigo,
                authentication.getName()
        );

        String codigoSeguro = codigo.strip()
                .replaceAll("[^a-zA-Z0-9_-]", "_");

        String nomeArquivo =
                "agrosafe-lote-" + codigoSeguro + ".pdf";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(nomeArquivo)
                                .build()
                                .toString()
                )
                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store"
                )
                .body(pdf);
    }
}
