package br.com.agrosafe.backend.talhao;

import br.com.agrosafe.backend.talhao.dto.HistoricoItemResponse;
import br.com.agrosafe.backend.talhao.dto.TipoHistorico;
import br.com.agrosafe.backend.talhao.dto.TalhaoRequest;
import br.com.agrosafe.backend.talhao.dto.TalhaoResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Leitura: qualquer usuário autenticado. Escrita: somente Gestor (RF01).
 * O @PreAuthorize só vale se a configuração de segurança tiver @EnableMethodSecurity
 * e o perfil GESTOR virar a autoridade ROLE_GESTOR (US-03).
 */

@RestController
@RequestMapping("/talhoes")
public class TalhaoController {
    private final TalhaoService service;
    private final HistoricoTalhaoService historicoService;

    public TalhaoController(TalhaoService service, HistoricoTalhaoService historicoService) {
        this.service = service;
        this.historicoService = historicoService;
    }

    @GetMapping
    public List<TalhaoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public TalhaoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    /**
     * US-23: histórico de aplicações e colheitas. Gestor e Operador (somente leitura).
     * US-24: filtros opcionais por período (dataInicio/dataFim, formato yyyy-MM-dd, inclusivos),
     * tipo (APLICACAO ou COLHEITA) e defensivoId. Sem parâmetros, devolve tudo.
     */
    @GetMapping("/{id}/historico")
    @PreAuthorize("hasAnyRole('GESTOR','OPERADOR')")
    public List<HistoricoItemResponse> historico(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) TipoHistorico tipo,
            @RequestParam(required = false) Long defensivoId) {
        return historicoService.consultar(id, dataInicio, dataFim, tipo, defensivoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('GESTOR')")
    public TalhaoResponse criar(@Valid @RequestBody TalhaoRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('GESTOR')")
    public TalhaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody TalhaoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('GESTOR')")
    public void remover(@PathVariable Long id) {
        service.remover(id);
    }
}