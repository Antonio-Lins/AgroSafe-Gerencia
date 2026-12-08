package br.com.agrosafe.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.talhao.HistoricoTalhaoService;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;
import br.com.agrosafe.backend.talhao.dto.HistoricoItemResponse;
import br.com.agrosafe.backend.talhao.dto.TipoHistorico;
import br.com.agrosafe.backend.usuario.Perfil;
import br.com.agrosafe.backend.usuario.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class HistoricoTalhaoServiceTest {

    private static final Long TALHAO_ID = 1L;

    @Mock
    private TalhaoRepository talhaoRepository;

    @Mock
    private AplicacaoRepository aplicacaoRepository;

    @Mock
    private ColheitaRepository colheitaRepository;

    private HistoricoTalhaoService service;
    private Talhao talhao;
    private Defensivo defensivo;
    private Usuario gestor;
    private Usuario operador;

    @BeforeEach
    void setUp() {
        service = new HistoricoTalhaoService(talhaoRepository, aplicacaoRepository, colheitaRepository);

        talhao = new Talhao("A1", new BigDecimal("12.00"), "Soja");
        ReflectionTestUtils.setField(talhao, "id", TALHAO_ID);

        defensivo = new Defensivo("Produto A", "Glifosato", 15);
        ReflectionTestUtils.setField(defensivo, "id", 7L);

        gestor = new Usuario("Gestor", "gestor@agrosafe.com", "hash", Perfil.GESTOR);
        ReflectionTestUtils.setField(gestor, "id", 3L);

        operador = new Usuario("Operador", "operador@agrosafe.com", "hash", Perfil.OPERADOR);
        ReflectionTestUtils.setField(operador, "id", 4L);
    }

    @Test
    @DisplayName("Cenário 1: mistura aplicações e colheitas do mais recente ao mais antigo")
    void ordenaDoMaisRecenteAoMaisAntigo() {
        Aplicacao antiga = aplicacao(1L, LocalDate.of(2026, 10, 1));
        Aplicacao recente = aplicacao(2L, LocalDate.of(2026, 10, 10));
        Colheita colheita = colheita(10L, LocalDate.of(2026, 10, 20), "500.50");

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        // Entram fora de ordem de propósito: quem ordena é o serviço.
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(antiga, recente));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(colheita));

        List<HistoricoItemResponse> historico = service.consultar(TALHAO_ID);

        assertThat(historico)
                .extracting(HistoricoItemResponse::tipo, HistoricoItemResponse::id)
                .containsExactly(
                        tuple(TipoHistorico.COLHEITA, 10L),
                        tuple(TipoHistorico.APLICACAO, 2L),
                        tuple(TipoHistorico.APLICACAO, 1L));
    }

    @Test
    @DisplayName("Cenário 1: aplicação mostra defensivo, data e liberação calculada")
    void aplicacaoTrazDefensivoDataELiberacao() {
        Aplicacao aplicacao = aplicacao(2L, LocalDate.of(2026, 10, 10));

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(aplicacao));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of());

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        assertThat(item.tipo()).isEqualTo(TipoHistorico.APLICACAO);
        assertThat(item.id()).isEqualTo(2L);
        assertThat(item.defensivoId()).isEqualTo(7L);
        assertThat(item.defensivoNome()).isEqualTo("Produto A");
        assertThat(item.dataReferencia()).isEqualTo(LocalDate.of(2026, 10, 10));
        assertThat(item.dataLiberacaoCalculada()).isEqualTo(LocalDate.of(2026, 10, 25));
        assertThat(item.quantidade()).isNull();
        assertThat(item.cancelado()).isFalse();
        assertThat(item.motivoCancelamento()).isNull();
    }

    @Test
    @DisplayName("Cenário 1: colheita mostra data e quantidade")
    void colheitaTrazDataEQuantidade() {
        Colheita colheita = colheita(10L, LocalDate.of(2026, 10, 20), "500.50");

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of());
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(colheita));

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        assertThat(item.tipo()).isEqualTo(TipoHistorico.COLHEITA);
        assertThat(item.id()).isEqualTo(10L);
        assertThat(item.dataReferencia()).isEqualTo(LocalDate.of(2026, 10, 20));
        assertThat(item.quantidade()).isEqualByComparingTo("500.50");
        assertThat(item.defensivoNome()).isNull();
        assertThat(item.dataLiberacaoCalculada()).isNull();
        assertThat(item.cancelado()).isFalse();
    }

    @Test
    @DisplayName("Na mesma data, o registro de maior id vem primeiro")
    void mesmaDataDesempataPeloMaiorId() {
        LocalDate dia = LocalDate.of(2026, 10, 10);
        Aplicacao aplicacao5 = aplicacao(5L, dia);
        Aplicacao aplicacao6 = aplicacao(6L, dia);
        Colheita colheita7 = colheita(7L, dia, "100");

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(aplicacao5, aplicacao6));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(colheita7));

        assertThat(service.consultar(TALHAO_ID))
                .extracting(HistoricoItemResponse::tipo, HistoricoItemResponse::id)
                .containsExactly(
                        tuple(TipoHistorico.COLHEITA, 7L),
                        tuple(TipoHistorico.APLICACAO, 6L),
                        tuple(TipoHistorico.APLICACAO, 5L));
    }

    @Test
    @DisplayName("Cenário 2: aplicação cancelada continua no histórico, marcada e com motivo")
    void aplicacaoCanceladaApareceMarcadaComMotivo() {
        Aplicacao aplicacao = aplicacao(2L, LocalDate.of(2026, 10, 10));
        LocalDateTime canceladaEm = LocalDateTime.of(2026, 10, 12, 9, 30);
        aplicacao.cancelar("Aplicação lançada no talhão errado", gestor, canceladaEm);

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(aplicacao));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of());

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        assertThat(item.cancelado()).isTrue();
        assertThat(item.motivoCancelamento()).isEqualTo("Aplicação lançada no talhão errado");
        assertThat(item.dataHoraCancelamento()).isEqualTo(canceladaEm);
        // Os dados originais são preservados.
        assertThat(item.defensivoNome()).isEqualTo("Produto A");
        assertThat(item.dataLiberacaoCalculada()).isEqualTo(LocalDate.of(2026, 10, 25));
    }

    @Test
    @DisplayName("Cenário 2: colheita cancelada continua no histórico, marcada e com motivo")
    void colheitaCanceladaApareceMarcadaComMotivo() {
        Colheita colheita = colheita(10L, LocalDate.of(2026, 10, 20), "500.50");
        LocalDateTime canceladaEm = LocalDateTime.of(2026, 10, 21, 14, 0);
        colheita.cancelar("Quantidade digitada errada", gestor, canceladaEm);

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of());
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(colheita));

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        assertThat(item.cancelado()).isTrue();
        assertThat(item.motivoCancelamento()).isEqualTo("Quantidade digitada errada");
        assertThat(item.dataHoraCancelamento()).isEqualTo(canceladaEm);
        assertThat(item.quantidade()).isEqualByComparingTo("500.50");
    }

    // ------------------------------------------------------------------
    // US-25: autor, data/hora do registro e dados do cancelamento
    // ------------------------------------------------------------------

    @Test
    @DisplayName("US-25 Cenário 1 e 3: aplicação ativa traz autor e data/hora do registro e cancelamento nulo")
    void aplicacaoAtivaTrazAutorEDataHoraSemCancelamento() {
        LocalDateTime registradaEm = LocalDateTime.of(2026, 10, 10, 8, 15);
        Aplicacao aplicacao = aplicacao(2L, LocalDate.of(2026, 10, 10));
        aplicacao.registrarEm(registradaEm);

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(aplicacao));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of());

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        assertThat(item.autorRegistro()).isEqualTo("Gestor");
        assertThat(item.dataHoraRegistro()).isEqualTo(registradaEm);
        assertThat(item.cancelado()).isFalse();
        assertThat(item.motivoCancelamento()).isNull();
        assertThat(item.autorCancelamento()).isNull();
        assertThat(item.dataHoraCancelamento()).isNull();
    }

    @Test
    @DisplayName("US-25 Cenário 1 e 3: colheita ativa traz autor e data/hora do registro e cancelamento nulo")
    void colheitaAtivaTrazAutorEDataHoraSemCancelamento() {
        LocalDateTime registradaEm = LocalDateTime.of(2026, 10, 20, 17, 45);
        Colheita colheita = new Colheita(talhao, operador, LocalDate.of(2026, 10, 20), new BigDecimal("500.50"));
        ReflectionTestUtils.setField(colheita, "id", 10L);
        colheita.registrarEm(registradaEm);

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of());
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(colheita));

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        assertThat(item.autorRegistro()).isEqualTo("Operador");
        assertThat(item.dataHoraRegistro()).isEqualTo(registradaEm);
        assertThat(item.cancelado()).isFalse();
        assertThat(item.motivoCancelamento()).isNull();
        assertThat(item.autorCancelamento()).isNull();
        assertThat(item.dataHoraCancelamento()).isNull();
    }

    @Test
    @DisplayName("US-25 Cenário 2: aplicação cancelada traz motivo, autor e data/hora do cancelamento")
    void aplicacaoCanceladaTrazMotivoAutorEDataHora() {
        LocalDateTime registradaEm = LocalDateTime.of(2026, 10, 10, 8, 15);
        LocalDateTime canceladaEm = LocalDateTime.of(2026, 10, 12, 9, 30);
        Aplicacao aplicacao = new Aplicacao(talhao, defensivo, operador, LocalDate.of(2026, 10, 10),
                LocalDate.of(2026, 10, 25));
        ReflectionTestUtils.setField(aplicacao, "id", 2L);
        aplicacao.registrarEm(registradaEm);
        aplicacao.cancelar("Aplicação lançada no talhão errado", gestor, canceladaEm);

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(aplicacao));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of());

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        // O autor do registro e quem cancelou são pessoas diferentes.
        assertThat(item.autorRegistro()).isEqualTo("Operador");
        assertThat(item.dataHoraRegistro()).isEqualTo(registradaEm);
        assertThat(item.cancelado()).isTrue();
        assertThat(item.motivoCancelamento()).isEqualTo("Aplicação lançada no talhão errado");
        assertThat(item.autorCancelamento()).isEqualTo("Gestor");
        assertThat(item.dataHoraCancelamento()).isEqualTo(canceladaEm);
    }

    @Test
    @DisplayName("US-25 Cenário 2: colheita cancelada traz motivo, autor e data/hora do cancelamento")
    void colheitaCanceladaTrazMotivoAutorEDataHora() {
        LocalDateTime registradaEm = LocalDateTime.of(2026, 10, 20, 17, 45);
        LocalDateTime canceladaEm = LocalDateTime.of(2026, 10, 21, 14, 0);
        Colheita colheita = new Colheita(talhao, operador, LocalDate.of(2026, 10, 20), new BigDecimal("500.50"));
        ReflectionTestUtils.setField(colheita, "id", 10L);
        colheita.registrarEm(registradaEm);
        colheita.cancelar("Quantidade digitada errada", gestor, canceladaEm);

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of());
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(colheita));

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        assertThat(item.autorRegistro()).isEqualTo("Operador");
        assertThat(item.dataHoraRegistro()).isEqualTo(registradaEm);
        assertThat(item.cancelado()).isTrue();
        assertThat(item.motivoCancelamento()).isEqualTo("Quantidade digitada errada");
        assertThat(item.autorCancelamento()).isEqualTo("Gestor");
        assertThat(item.dataHoraCancelamento()).isEqualTo(canceladaEm);
    }

    @Test
    @DisplayName("US-25: registro anterior à V4 (sem hora gravada) devolve dataHoraRegistro nula e mantém o autor")
    void registroSemDataHoraGravadaDevolveNulo() {
        Aplicacao aplicacao = aplicacao(2L, LocalDate.of(2026, 10, 10));

        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(aplicacao));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of());

        HistoricoItemResponse item = service.consultar(TALHAO_ID).get(0);

        assertThat(item.autorRegistro()).isEqualTo("Gestor");
        assertThat(item.dataHoraRegistro()).isNull();
    }

    @Test
    @DisplayName("Cenário 3: talhão sem aplicações nem colheitas devolve lista vazia")
    void talhaoSemRegistrosDevolveListaVazia() {
        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of());
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of());

        assertThat(service.consultar(TALHAO_ID)).isEmpty();
    }

    @Test
    @DisplayName("Cenário 5: talhão inexistente lança ResourceNotFoundException e não consulta o histórico")
    void talhaoInexistenteLancaNaoEncontrado() {
        when(talhaoRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.consultar(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Talhão não encontrado.");

        verify(aplicacaoRepository, never()).buscarHistoricoPorTalhao(99L);
        verify(colheitaRepository, never()).findByTalhaoId(99L);
    }


    /** Defensivo com 15 dias de carência: a liberação é 15 dias depois da aplicação. */
    private Aplicacao aplicacao(Long id, LocalDate dataAplicacao) {
        Aplicacao aplicacao = new Aplicacao(talhao, defensivo, gestor, dataAplicacao,
                defensivo.calcularDataLiberacao(dataAplicacao));
        ReflectionTestUtils.setField(aplicacao, "id", id);
        return aplicacao;
    }

    private Colheita colheita(Long id, LocalDate dataColheita, String quantidade) {
        Colheita colheita = new Colheita(talhao, gestor, dataColheita, new BigDecimal(quantidade));
        ReflectionTestUtils.setField(colheita, "id", id);
        return colheita;
    }
}