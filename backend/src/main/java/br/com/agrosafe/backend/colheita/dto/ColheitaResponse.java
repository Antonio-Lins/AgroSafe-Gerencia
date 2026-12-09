package br.com.agrosafe.backend.colheita.dto;

import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.lote.Lote;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ColheitaResponse(
        Long id,
        Long talhaoId,
        String talhaoCodigo,
        Long usuarioId,
        LocalDate dataColheita,
        BigDecimal quantidade,
        Long loteId,
        String loteCodigo
) {

    public static ColheitaResponse de(Colheita colheita, Lote lote) {
        return new ColheitaResponse(
                colheita.getId(),
                colheita.getTalhao().getId(),
                colheita.getTalhao().getCodigo(),
                colheita.getUsuario().getId(),
                colheita.getDataColheita(),
                colheita.getQuantidade(),
                lote.getId(),
                lote.getCodigo()
        );
    }
}
