
package br.com.agrosafe.backend.lote;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.lote.dto.AplicacaoDoLoteResponse;
import br.com.agrosafe.backend.lote.dto.LoteDetalheResponse;
import br.com.agrosafe.backend.lote.dto.LoteResumoResponse;
import br.com.agrosafe.backend.shared.exception.BusinessException;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.talhao.TalhaoRepository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * US-34: consulta de rastreabilidade de um lote.
 * US-35: listagem de lotes por talhão e período.
 */
@Service
public class LoteService {

    static final String SEM_APLICACOES =
            "Não há aplicações anteriores a esta colheita.";

    private final LoteRepository loteRepository;
    private final AplicacaoRepository aplicacaoRepository;
    private final TalhaoRepository talhaoRepository;

    public LoteService(
            LoteRepository loteRepository,
            AplicacaoRepository aplicacaoRepository,
            TalhaoRepository talhaoRepository) {

        this.loteRepository = loteRepository;
        this.aplicacaoRepository = aplicacaoRepository;
        this.talhaoRepository = talhaoRepository;
    }

    // US-34: consulta detalhada de rastreabilidade.
    @Transactional(readOnly = true)
    public LoteDetalheResponse consultar(String codigo) {

        Lote lote = loteRepository
                .findByCodigo(codigo == null ? "" : codigo.strip())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Lote não encontrado.")
                );

        Colheita colheita = lote.getColheita();

        List<Aplicacao> aplicacoes =
                aplicacaoRepository.buscarAteDataColheita(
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

        String mensagem =
                ativas.isEmpty() ? SEM_APLICACOES : null;

        return LoteDetalheResponse.de(
                lote, ativas, canceladas, mensagem
        );
    }

    // US-35: listagem com período opcional e inclusivo.
    @Transactional(readOnly = true)
    public List<LoteResumoResponse> listar(
            Long talhaoId,
            LocalDate dataInicial,
            LocalDate dataFinal) {

        validarPeriodo(dataInicial, dataFinal);

        if (!talhaoRepository.existsById(talhaoId)) {
            throw new ResourceNotFoundException(
                    "Talhão não encontrado."
            );
        }

        LocalDate inicio = dataInicial != null
                ? dataInicial
                : LocalDate.of(1, 1, 1);

        LocalDate fim = dataFinal != null
                ? dataFinal
                : LocalDate.of(9999, 12, 31);

        return loteRepository
                .buscarPorTalhaoEPeriodo(talhaoId, inicio, fim)
                .stream()
                .map(LoteResumoResponse::de)
                .toList();
    }

    private static void validarPeriodo(
            LocalDate dataInicial,
            LocalDate dataFinal) {

        if (dataInicial != null
                && dataFinal != null
                && dataInicial.isAfter(dataFinal)) {

            throw new BusinessException(
                    "Período inválido: a data inicial não pode ser posterior à data final.",
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}
