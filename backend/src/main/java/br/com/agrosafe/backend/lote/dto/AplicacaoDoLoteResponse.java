package br.com.agrosafe.backend.lote.dto;

import br.com.agrosafe.backend.aplicacao.Aplicacao;

import java.time.LocalDate;

/** US-34: aplicação do talhão exibida na consulta de um lote. */
public record AplicacaoDoLoteResponse(
        Long id,
        String defensivo,
        String principioAtivo,
        LocalDate dataAplicacao,
        LocalDate dataLiberacao,
        boolean cancelada,
        String motivoCancelamento
) {

    public static AplicacaoDoLoteResponse de(Aplicacao aplicacao) {
        return new AplicacaoDoLoteResponse(
                aplicacao.getId(),
                aplicacao.getDefensivo().getNomeComercial(),
                aplicacao.getDefensivo().getPrincipioAtivo(),
                aplicacao.getDataAplicacao(),
                aplicacao.getDataLiberacaoCalculada(),
                aplicacao.isCancelada(),
                aplicacao.getMotivoCancelamento()
        );
    }
}
