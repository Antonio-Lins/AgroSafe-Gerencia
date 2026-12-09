package br.com.agrosafe.backend.talhao;

import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.shared.exception.BusinessException;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.talhao.dto.HistoricoItemResponse;
import br.com.agrosafe.backend.talhao.dto.TipoHistorico;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * US-23: histórico do talhão. Reúne aplicações e colheitas (inclusive as canceladas, que
 * continuam no histórico marcadas como canceladas) e devolve do mais recente ao mais antigo.
 *
 * US-24: aceita filtros opcionais (período inclusivo, tipo de registro e defensivo), combinados com E.
 *
 * Fica em um serviço próprio para não alterar o construtor do TalhaoService.
 */
@Service
public class HistoricoTalhaoService {

    /**
     * Mais recente primeiro. Na mesma data, o maior id vem antes; o tipo só desempata ids
     * iguais de tabelas diferentes, para a ordem ser sempre a mesma.
     */
    private static final Comparator<HistoricoItemResponse> MAIS_RECENTE_PRIMEIRO =
            Comparator.comparing(HistoricoItemResponse::dataReferencia).reversed()
                    .thenComparing(HistoricoItemResponse::id, Comparator.reverseOrder())
                    .thenComparing(HistoricoItemResponse::tipo);

    private final TalhaoRepository talhaoRepository;
    private final AplicacaoRepository aplicacaoRepository;
    private final ColheitaRepository colheitaRepository;

    public HistoricoTalhaoService(TalhaoRepository talhaoRepository,
                                  AplicacaoRepository aplicacaoRepository,
                                  ColheitaRepository colheitaRepository) {
        this.talhaoRepository = talhaoRepository;
        this.aplicacaoRepository = aplicacaoRepository;
        this.colheitaRepository = colheitaRepository;
    }

    /** Histórico completo, sem filtros (US-23). */
    @Transactional(readOnly = true)
    public List<HistoricoItemResponse> consultar(Long talhaoId) {
        return consultar(talhaoId, null, null, null, null);
    }

    /**
     * US-24: histórico filtrado. Todos os filtros são opcionais (null = não filtra).
     * - dataInicio/dataFim: período inclusivo nas duas pontas;
     * - tipo: só aplicações ou só colheitas;
     * - defensivoId: só aplicações daquele defensivo (colheitas não têm defensivo,
     *   então tipo=COLHEITA junto com defensivoId devolve lista vazia, sem erro).
     *
     * @throws BusinessException (HTTP 400) quando dataInicio é posterior a dataFim.
     */
    @Transactional(readOnly = true)
    public List<HistoricoItemResponse> consultar(Long talhaoId,
                                                 LocalDate dataInicio,
                                                 LocalDate dataFim,
                                                 TipoHistorico tipo,
                                                 Long defensivoId) {
        validarPeriodo(dataInicio, dataFim);

        if (!talhaoRepository.existsById(talhaoId)) {
            throw new ResourceNotFoundException("Talhão não encontrado.");
        }

        boolean incluirAplicacoes = tipo == null || tipo == TipoHistorico.APLICACAO;
        // Colheita não tem defensivo: filtrar por defensivo exclui as colheitas.
        boolean incluirColheitas = (tipo == null || tipo == TipoHistorico.COLHEITA) && defensivoId == null;

        List<HistoricoItemResponse> historico = new ArrayList<>();
        if (incluirAplicacoes) {
            aplicacaoRepository.buscarHistoricoPorTalhao(talhaoId).stream()
                    .map(HistoricoItemResponse::de)
                    .filter(item -> defensivoId == null || defensivoId.equals(item.defensivoId()))
                    .forEach(historico::add);
        }
        if (incluirColheitas) {
            colheitaRepository.findByTalhaoId(talhaoId).stream()
                    .map(HistoricoItemResponse::de)
                    .forEach(historico::add);
        }

        List<HistoricoItemResponse> resultado = new ArrayList<>(historico.stream()
                .filter(item -> dentroDoPeriodo(item.dataReferencia(), dataInicio, dataFim))
                .toList());
        resultado.sort(MAIS_RECENTE_PRIMEIRO);
        return resultado;
    }

    private static void validarPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim)) {
            throw new BusinessException(
                    "Período inválido: a data inicial não pode ser posterior à data final.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    /** Inclusivo: um registro exatamente em dataInicio ou em dataFim entra. */
    private static boolean dentroDoPeriodo(LocalDate data, LocalDate dataInicio, LocalDate dataFim) {
        return (dataInicio == null || !data.isBefore(dataInicio))
                && (dataFim == null || !data.isAfter(dataFim));
    }
}