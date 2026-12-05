package br.com.agrosafe.backend.talhao;

import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.talhao.dto.HistoricoItemResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * US-23: histórico do talhão. Reúne aplicações e colheitas (inclusive as canceladas, que
 * continuam no histórico marcadas como canceladas) e devolve do mais recente ao mais antigo.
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

    @Transactional(readOnly = true)
    public List<HistoricoItemResponse> consultar(Long talhaoId) {
        if (!talhaoRepository.existsById(talhaoId)) {
            throw new ResourceNotFoundException("Talhão não encontrado.");
        }

        List<HistoricoItemResponse> historico = new ArrayList<>();
        aplicacaoRepository.buscarHistoricoPorTalhao(talhaoId)
                .forEach(aplicacao -> historico.add(HistoricoItemResponse.de(aplicacao)));
        colheitaRepository.findByTalhaoId(talhaoId)
                .forEach(colheita -> historico.add(HistoricoItemResponse.de(colheita)));

        historico.sort(MAIS_RECENTE_PRIMEIRO);
        return historico;
    }
}