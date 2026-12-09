package br.com.agrosafe.backend.lote;

import br.com.agrosafe.backend.lote.dto.LoteDetalheResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** US-34: Gestor e Operador consultam um lote (somente leitura). */
@RestController
@RequestMapping("/lotes")
public class LoteController {

    private final LoteService service;

    public LoteController(LoteService service) {
        this.service = service;
    }

    @GetMapping("/{codigo}")
    @PreAuthorize("hasAnyRole('GESTOR','OPERADOR')")
    public LoteDetalheResponse consultar(@PathVariable String codigo) {
        return service.consultar(codigo);
    }
}
