package br.com.agrosafe.backend.lote;

import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.talhao.Talhao;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/** US-33: lote gerado por uma colheita aceita (um lote por colheita). */
@Entity
@Table(name = "lotes")
public class Lote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "colheita_id", nullable = false, unique = true)
    private Colheita colheita;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "talhao_id", nullable = false)
    private Talhao talhao;

    protected Lote() {
        // exigido pelo JPA
    }

    public Lote(String codigo, Colheita colheita, Talhao talhao) {
        this.codigo = codigo;
        this.colheita = colheita;
        this.talhao = talhao;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Colheita getColheita() {
        return colheita;
    }

    public Talhao getTalhao() {
        return talhao;
    }

    // US-36: a situação do lote acompanha a situação da colheita.
    public boolean isCancelado() {
        return colheita.isCancelada();
    }

    public String getMotivoCancelamento() {
        return isCancelado()
                ? colheita.getMotivoCancelamento()
                : null;
    }
}
