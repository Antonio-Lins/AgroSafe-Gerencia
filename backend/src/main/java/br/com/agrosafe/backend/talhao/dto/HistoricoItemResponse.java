package br.com.agrosafe.backend.talhao.dto;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.usuario.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Item unificado do histórico do talhão (US-23, enriquecido na US-25): uma aplicação ou uma colheita.
 *
 * "dataReferencia" é a data usada para ordenar do mais recente ao mais antigo
 * (data da aplicação ou data da colheita). Os campos específicos do outro tipo vêm nulos:
 * - APLICACAO: defensivoId, defensivoNome e dataLiberacaoCalculada (a carência, RN02).
 * - COLHEITA: quantidade.
 *
 * Auditoria (US-25):
 * - autorRegistro e dataHoraRegistro: quem registrou e quando (dataHoraRegistro é nula apenas em
 *   registros anteriores à migration V4, cuja hora real não foi guardada).
 * - motivoCancelamento, autorCancelamento e dataHoraCancelamento só vêm preenchidos quando
 *   "cancelado" é true; caso contrário vêm sempre nulos.
 */
public record HistoricoItemResponse(
        TipoHistorico tipo,
        Long id,
        LocalDate dataReferencia,
        Long defensivoId,
        String defensivoNome,
        LocalDate dataLiberacaoCalculada,
        BigDecimal quantidade,
        String autorRegistro,
        LocalDateTime dataHoraRegistro,
        boolean cancelado,
        String motivoCancelamento,
        String autorCancelamento,
        LocalDateTime dataHoraCancelamento
) {

    public static HistoricoItemResponse de(Aplicacao aplicacao) {
        boolean cancelado = aplicacao.isCancelada();
        return new HistoricoItemResponse(
                TipoHistorico.APLICACAO,
                aplicacao.getId(),
                aplicacao.getDataAplicacao(),
                aplicacao.getDefensivo().getId(),
                aplicacao.getDefensivo().getNomeComercial(),
                aplicacao.getDataLiberacaoCalculada(),
                null,
                nomeDe(aplicacao.getUsuario()),
                aplicacao.getRegistradaEm(),
                cancelado,
                cancelado ? aplicacao.getMotivoCancelamento() : null,
                cancelado ? nomeDe(aplicacao.getCanceladaPor()) : null,
                cancelado ? aplicacao.getCanceladaEm() : null);
    }

    public static HistoricoItemResponse de(Colheita colheita) {
        boolean cancelado = colheita.isCancelada();
        return new HistoricoItemResponse(
                TipoHistorico.COLHEITA,
                colheita.getId(),
                colheita.getDataColheita(),
                null,
                null,
                null,
                colheita.getQuantidade(),
                nomeDe(colheita.getUsuario()),
                colheita.getRegistradaEm(),
                cancelado,
                cancelado ? colheita.getMotivoCancelamento() : null,
                cancelado ? nomeDe(colheita.getCanceladaPor()) : null,
                cancelado ? colheita.getCanceladaEm() : null);
    }

    private static String nomeDe(Usuario usuario) {
        return usuario == null ? null : usuario.getNome();
    }
}