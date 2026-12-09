package br.com.agrosafe.backend.lote.dto;

import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.lote.Lote;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * US-34: resposta da consulta de um lote.
 * "aplicacoes" traz as aplicações não canceladas até a data da colheita;
 * "aplicacoesCanceladas" traz, à parte, as canceladas no mesmo período;
 * "mensagem" só vem preenchida quando não há aplicações ativas
 * anteriores à colheita.
 *
 * US-36: a situação do lote acompanha o cancelamento da colheita.
 * O lote cancelado permanece consultável, com seu código e histórico
 * preservados.
 */
public record LoteDetalheResponse(
        Long id,
        String codigo,
        Long colheitaId,
        Long talhaoId,
        String talhaoCodigo,
        LocalDate dataColheita,
        BigDecimal quantidade,
        boolean cancelado,
        String motivoCancelamento,
        List<AplicacaoDoLoteResponse> aplicacoes,
        List<AplicacaoDoLoteResponse> aplicacoesCanceladas,
        String mensagem
) {

    public static LoteDetalheResponse de(
            Lote lote,
            List<AplicacaoDoLoteResponse> aplicacoes,
            List<AplicacaoDoLoteResponse> aplicacoesCanceladas,
            String mensagem) {

        Colheita colheita = lote.getColheita();

        return new LoteDetalheResponse(
                lote.getId(),
                lote.getCodigo(),
                colheita.getId(),
                lote.getTalhao().getId(),
                lote.getTalhao().getCodigo(),
                colheita.getDataColheita(),
                colheita.getQuantidade(),
                lote.isCancelado(),
                lote.getMotivoCancelamento(),
                aplicacoes,
                aplicacoesCanceladas,
                mensagem
        );
    }
}
