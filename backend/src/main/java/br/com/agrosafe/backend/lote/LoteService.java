package br.com.agrosafe.backend.lote;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.lote.dto.AplicacaoDoLoteResponse;
import br.com.agrosafe.backend.lote.dto.LoteDetalheResponse;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** US-34: consulta de lote e do que foi aplicado no talhão antes da colheita. */
@Service
public class LoteService {

    static final String SEM_APLICACOES =
            "Não há aplicações anteriores a esta colheita.";

    private final LoteRepository loteRepository;
    private final AplicacaoRepository aplicacaoRepository;

    public LoteService(
            LoteRepository loteRepository,
            AplicacaoRepository aplicacaoRepository) {

        this.loteRepository = loteRepository;
        this.aplicacaoRepository = aplicacaoRepository;
    }

    @Transactional(readOnly = true)
    public LoteDetalheResponse consultar(String codigo) {

        Lote lote = loteRepository
                .findByCodigo(codigo == null ? "" : codigo.strip())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Lote não encontrado.")
                );

        Colheita colheita = lote.getColheita();

        // Somente aplicações do talhão com data até a data da colheita (inclusive).
        List<Aplicacao> aplicacoes = aplicacaoRepository.buscarAteDataColheita(
                lote.getTalhao().getId(),
                colheita.getDataColheita()
        );

        List<AplicacaoDoLoteResponse> ativas = aplicacoes.stream()
                .filter(a -> !a.isCancelada())
                .map(AplicacaoDoLoteResponse::de)
                .toList();

        List<AplicacaoDoLoteResponse> canceladas = aplicacoes.stream()
                .filter(Aplicacao::isCancelada)
                .map(AplicacaoDoLoteResponse::de)
                .toList();

        String mensagem = ativas.isEmpty() ? SEM_APLICACOES : null;

        return LoteDetalheResponse.de(lote, ativas, canceladas, mensagem);
    }
}
