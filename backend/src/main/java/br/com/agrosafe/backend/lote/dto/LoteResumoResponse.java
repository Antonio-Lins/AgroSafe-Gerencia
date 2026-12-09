
package br.com.agrosafe.backend.lote.dto;

import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.lote.Lote;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * US-35: resumo de um lote para listagem por talhão e período.
 *
 * A situação do lote acompanha o cancelamento da colheita (US-36).
 * Os detalhes da rastreabilidade são consultados separadamente (US-34).
 */
public record LoteResumoResponse(
        Long id,
        String codigo,
        Long talhaoId,
        String talhaoCodigo,
        LocalDate dataColheita,
        BigDecimal quantidade,
        boolean cancelado
) {

    public static LoteResumoResponse de(Lote lote) {

        Colheita colheita = lote.getColheita();

        return new LoteResumoResponse(
                lote.getId(),
                lote.getCodigo(),
                lote.getTalhao().getId(),
                lote.getTalhao().getCodigo(),
                colheita.getDataColheita(),
                colheita.getQuantidade(),
                lote.isCancelado()
        );
    }
}

