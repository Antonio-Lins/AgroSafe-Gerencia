package br.com.agrosafe.backend.talhao.dto;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.colheita.Colheita;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Item unificado do histórico do talhão (US-23): uma aplicação ou uma colheita.
 *
 * "dataReferencia" é a data usada para ordenar do mais recente ao mais antigo
 * (data da aplicação ou data da colheita). Os campos específicos do outro tipo vêm nulos:
 * - APLICACAO: defensivoId, defensivoNome e dataLiberacaoCalculada (a carência, RN02).
 * - COLHEITA: quantidade.
 * Os campos de cancelamento só vêm preenchidos quando "cancelada" é true.
 */
public record HistoricoItemResponse(
        TipoHistorico tipo,
        Long id,
        LocalDate dataReferencia,
        Long defensivoId,
        String defensivoNome,
        LocalDate dataLiberacaoCalculada,
        BigDecimal quantidade,
        boolean cancelada,
        String motivoCancelamento,
        LocalDateTime canceladaEm
) {

    public static HistoricoItemResponse de(Aplicacao aplicacao) {
        return new HistoricoItemResponse(
                TipoHistorico.APLICACAO,
                aplicacao.getId(),
                aplicacao.getDataAplicacao(),
                aplicacao.getDefensivo().getId(),
                aplicacao.getDefensivo().getNomeComercial(),
                aplicacao.getDataLiberacaoCalculada(),
                null,
                aplicacao.isCancelada(),
                aplicacao.getMotivoCancelamento(),
                aplicacao.getCanceladaEm());
    }

    public static HistoricoItemResponse de(Colheita colheita) {
        return new HistoricoItemResponse(
                TipoHistorico.COLHEITA,
                colheita.getId(),
                colheita.getDataColheita(),
                null,
                null,
                null,
                colheita.getQuantidade(),
                colheita.isCancelada(),
                colheita.getMotivoCancelamento(),
                colheita.getCanceladaEm());
    }
}