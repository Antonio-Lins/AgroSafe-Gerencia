package br.com.agrosafe.backend.lote;

import br.com.agrosafe.backend.lote.dto.LoteDetalheResponse;
import br.com.agrosafe.backend.lote.dto.LoteResumoResponse;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * US-34 e US-35: consulta e listagem de lotes.
 * Gestor e Operador possuem acesso de leitura.
 */
@RestController
@RequestMapping("/lotes")
public class LoteController {

    private final LoteService service;

    public LoteController(LoteService service) {
        this.service = service;
    }

    // US-34: consulta detalhada.
    @GetMapping("/{codigo}")
    @PreAuthorize("hasAnyRole('GESTOR','OPERADOR')")
    public LoteDetalheResponse consultar(
            @PathVariable String codigo) {

        return service.consultar(codigo);
    }

    // US-35: lista lotes por talhão e período.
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
}
