package br.com.agrosafe.backend.aplicacao;

import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "aplicacoes")
public class Aplicacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "talhao_id")
    private Talhao talhao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "defensivo_id")
    private Defensivo defensivo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "data_aplicacao", nullable = false)
    private LocalDate dataAplicacao;

    @Column(name = "data_liberacao_calculada", nullable = false)
    private LocalDate dataLiberacaoCalculada;

    // US-25: momento em que o registro foi feito (nulo só em registros anteriores à V4).
    @Column(name = "registrada_em")
    private LocalDateTime registradaEm;

    @Column(nullable = false)
    private boolean cancelada = false;

    @Column(name = "motivo_cancelamento", length = 500)
    private String motivoCancelamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelada_por_id")
    private Usuario canceladaPor;

    @Column(name = "cancelada_em")
    private LocalDateTime canceladaEm;

    protected Aplicacao() {
        // Exigido pelo JPA
    }

    public Aplicacao(Talhao talhao,
                     Defensivo defensivo,
                     Usuario usuario,
                     LocalDate dataAplicacao,
                     LocalDate dataLiberacaoCalculada) {
        this.talhao = talhao;
        this.defensivo = defensivo;
        this.usuario = usuario;
        this.dataAplicacao = dataAplicacao;
        this.dataLiberacaoCalculada = dataLiberacaoCalculada;
    }

    // US-25: carimba a data/hora do registro (o serviço informa via Clock; isto é só uma garantia).
    @PrePersist
    void carimbarRegistro() {
        if (registradaEm == null) {
            registradaEm = LocalDateTime.now(ZoneId.of("America/Fortaleza"));
        }
    }

    public void registrarEm(LocalDateTime dataHora) {
        this.registradaEm = dataHora;
    }

    // US-20: registra o cancelamento sem excluir a aplicação.
    public void cancelar(String motivo, Usuario responsavel, LocalDateTime dataHora) {
        this.cancelada = true;
        this.motivoCancelamento = motivo;
        this.canceladaPor = responsavel;
        this.canceladaEm = dataHora;
    }

    public Long getId() {
        return id;
    }

    public Talhao getTalhao() {
        return talhao;
    }

    public Defensivo getDefensivo() {
        return defensivo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDate getDataAplicacao() {
        return dataAplicacao;
    }

    public LocalDate getDataLiberacaoCalculada() {
        return dataLiberacaoCalculada;
    }

    public LocalDateTime getRegistradaEm() {
        return registradaEm;
    }

    public boolean isCancelada() {
        return cancelada;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    public Usuario getCanceladaPor() {
        return canceladaPor;
    }

    public LocalDateTime getCanceladaEm() {
        return canceladaEm;
    }
}