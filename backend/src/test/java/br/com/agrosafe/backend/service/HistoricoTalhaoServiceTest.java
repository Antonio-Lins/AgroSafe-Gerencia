package br.com.agrosafe.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


import br.com.agrosafe.backend.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;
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

    // ------------------------------------------------------------------
    // US-24: filtros do histórico
    // ------------------------------------------------------------------

    @Test
    @DisplayName("US-24 Cenário 1: filtra por período, inclusive nas datas limite, mantendo a ordem e a auditoria")
    void filtraPorPeriodoInclusivo() {
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(
                aplicacao(1L, LocalDate.of(2026, 9, 30)),
                aplicacao(2L, LocalDate.of(2026, 10, 1)),
                aplicacao(3L, LocalDate.of(2026, 10, 10))));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(
                colheita(10L, LocalDate.of(2026, 10, 15), "100"),
                colheita(11L, LocalDate.of(2026, 10, 16), "200")));

        List<HistoricoItemResponse> historico = service.consultar(
                TALHAO_ID, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), null, null);

        assertThat(historico)
                .extracting(HistoricoItemResponse::tipo, HistoricoItemResponse::id)
                .containsExactly(
                        tuple(TipoHistorico.COLHEITA, 10L),
                        tuple(TipoHistorico.APLICACAO, 3L),
                        tuple(TipoHistorico.APLICACAO, 2L));
        // A auditoria da US-25 continua vindo nos itens filtrados.
        assertThat(historico).allSatisfy(item -> assertThat(item.autorRegistro()).isEqualTo("Gestor"));
    }

    @Test
    @DisplayName("US-24 Cenário 1: só data inicial filtra os registros dessa data em diante")
    void filtraSomenteComDataInicial() {
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(
                aplicacao(1L, LocalDate.of(2026, 9, 30)),
                aplicacao(2L, LocalDate.of(2026, 10, 1))));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of());

        List<HistoricoItemResponse> historico = service.consultar(
                TALHAO_ID, LocalDate.of(2026, 10, 1), null, null, null);

        assertThat(historico).extracting(HistoricoItemResponse::id).containsExactly(2L);
    }

    @Test
    @DisplayName("US-24 Cenário 1: só data final filtra os registros até essa data")
    void filtraSomenteComDataFinal() {
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(
                aplicacao(1L, LocalDate.of(2026, 9, 30)),
                aplicacao(2L, LocalDate.of(2026, 10, 1))));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of());

        List<HistoricoItemResponse> historico = service.consultar(
                TALHAO_ID, null, LocalDate.of(2026, 9, 30), null, null);

        assertThat(historico).extracting(HistoricoItemResponse::id).containsExactly(1L);
    }

    @Test
    @DisplayName("US-24 Cenário 1: data inicial igual à final devolve os registros daquele dia")
    void periodoDeUmUnicoDia() {
        LocalDate dia = LocalDate.of(2026, 10, 10);
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(
                aplicacao(1L, dia.minusDays(1)),
                aplicacao(2L, dia)));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(
                colheita(10L, dia, "100"),
                colheita(11L, dia.plusDays(1), "200")));

        List<HistoricoItemResponse> historico = service.consultar(TALHAO_ID, dia, dia, null, null);

        assertThat(historico)
                .extracting(HistoricoItemResponse::tipo, HistoricoItemResponse::id)
                .containsExactly(tuple(TipoHistorico.COLHEITA, 10L), tuple(TipoHistorico.APLICACAO, 2L));
    }

    @Test
    @DisplayName("US-24 Cenário 2: tipo APLICACAO devolve só aplicações e nem consulta colheitas")
    void filtraPorTipoAplicacao() {
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(
                aplicacao(1L, LocalDate.of(2026, 10, 1)),
                aplicacao(2L, LocalDate.of(2026, 10, 10))));

        List<HistoricoItemResponse> historico = service.consultar(
                TALHAO_ID, null, null, TipoHistorico.APLICACAO, null);

        assertThat(historico)
                .extracting(HistoricoItemResponse::tipo, HistoricoItemResponse::id)
                .containsExactly(tuple(TipoHistorico.APLICACAO, 2L), tuple(TipoHistorico.APLICACAO, 1L));
        verify(colheitaRepository, never()).findByTalhaoId(TALHAO_ID);
    }

    @Test
    @DisplayName("US-24 Cenário 2: tipo COLHEITA devolve só colheitas e nem consulta aplicações")
    void filtraPorTipoColheita() {
        stubTalhaoExiste();
        when(colheitaRepository.findByTalhaoId(TALHAO_ID)).thenReturn(List.of(
                colheita(10L, LocalDate.of(2026, 10, 20), "500.50"),
                colheita(11L, LocalDate.of(2026, 10, 25), "300")));

        List<HistoricoItemResponse> historico = service.consultar(
                TALHAO_ID, null, null, TipoHistorico.COLHEITA, null);

        assertThat(historico)
                .extracting(HistoricoItemResponse::tipo, HistoricoItemResponse::id)
                .containsExactly(tuple(TipoHistorico.COLHEITA, 11L), tuple(TipoHistorico.COLHEITA, 10L));
        verify(aplicacaoRepository, never()).buscarHistoricoPorTalhao(TALHAO_ID);
    }

    @Test
    @DisplayName("US-24 Cenário 3: filtro por defensivo devolve só as aplicações dele e exclui as colheitas")
    void filtraPorDefensivo() {
        Defensivo outro = defensivo(8L, "Produto B");
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(
                aplicacao(1L, LocalDate.of(2026, 10, 1)),
                aplicacao(2L, LocalDate.of(2026, 10, 5), outro),
                aplicacao(3L, LocalDate.of(2026, 10, 10))));

        List<HistoricoItemResponse> historico = service.consultar(TALHAO_ID, null, null, null, 7L);

        assertThat(historico)
                .extracting(HistoricoItemResponse::id, HistoricoItemResponse::defensivoId)
                .containsExactly(tuple(3L, 7L), tuple(1L, 7L));
        verify(colheitaRepository, never()).findByTalhaoId(TALHAO_ID);
    }

    @Test
    @DisplayName("US-24 Cenário 3: tipo COLHEITA combinado com defensivo devolve lista vazia, sem erro")
    void colheitaComDefensivoDevolveVazio() {
        stubTalhaoExiste();

        List<HistoricoItemResponse> historico = service.consultar(
                TALHAO_ID, null, null, TipoHistorico.COLHEITA, 7L);

        assertThat(historico).isEmpty();
        verify(aplicacaoRepository, never()).buscarHistoricoPorTalhao(TALHAO_ID);
        verify(colheitaRepository, never()).findByTalhaoId(TALHAO_ID);
    }

    @Test
    @DisplayName("US-24: combina período, tipo e defensivo ao mesmo tempo")
    void combinaTodosOsFiltros() {
        Defensivo outro = defensivo(8L, "Produto B");
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID)).thenReturn(List.of(
                aplicacao(1L, LocalDate.of(2026, 9, 20)),                // fora do período
                aplicacao(2L, LocalDate.of(2026, 10, 5), outro),         // outro defensivo
                aplicacao(3L, LocalDate.of(2026, 10, 10)),               // atende
                aplicacao(4L, LocalDate.of(2026, 11, 10))));             // fora do período

        List<HistoricoItemResponse> historico = service.consultar(
                TALHAO_ID, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31),
                TipoHistorico.APLICACAO, 7L);

        assertThat(historico).extracting(HistoricoItemResponse::id).containsExactly(3L);
    }

    @Test
    @DisplayName("US-24 Cenário 4: nenhum registro atende ao filtro, devolve lista vazia")
    void semResultadosDevolveListaVazia() {
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID))
                .thenReturn(List.of(aplicacao(1L, LocalDate.of(2026, 10, 1))));
        when(colheitaRepository.findByTalhaoId(TALHAO_ID))
                .thenReturn(List.of(colheita(10L, LocalDate.of(2026, 10, 20), "100")));

        List<HistoricoItemResponse> historico = service.consultar(
                TALHAO_ID, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), null, null);

        assertThat(historico).isEmpty();
    }

    @Test
    @DisplayName("US-24: defensivo sem aplicações naquele talhão devolve lista vazia")
    void defensivoSemAplicacoesDevolveVazio() {
        stubTalhaoExiste();
        when(aplicacaoRepository.buscarHistoricoPorTalhao(TALHAO_ID))
                .thenReturn(List.of(aplicacao(1L, LocalDate.of(2026, 10, 1))));

        assertThat(service.consultar(TALHAO_ID, null, null, null, 999L)).isEmpty();
    }

    @Test
    @DisplayName("US-24 Cenário 5: data inicial posterior à final lança BusinessException 400 e não consulta nada")
    void periodoInvalidoLancaBusinessException400() {
        assertThatThrownBy(() -> service.consultar(
                TALHAO_ID, LocalDate.of(2026, 10, 31), LocalDate.of(2026, 10, 1), null, null))
                .isInstanceOfSatisfying(BusinessException.class, ex -> {
                    assertThat(ex.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(ex.getMessage()).contains("Período inválido");
                });

        verify(talhaoRepository, never()).existsById(TALHAO_ID);
        verify(aplicacaoRepository, never()).buscarHistoricoPorTalhao(TALHAO_ID);
        verify(colheitaRepository, never()).findByTalhaoId(TALHAO_ID);
    }

    @Test
    @DisplayName("US-24: talhão inexistente continua lançando ResourceNotFoundException mesmo com filtros")
    void talhaoInexistenteComFiltros() {
        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(false);

        assertThatThrownBy(() -> service.consultar(
                TALHAO_ID, LocalDate.of(2026, 10, 1), null, TipoHistorico.APLICACAO, 7L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(aplicacaoRepository, never()).buscarHistoricoPorTalhao(TALHAO_ID);
        verify(colheitaRepository, never()).findByTalhaoId(TALHAO_ID);
    }

    private void stubTalhaoExiste() {
        when(talhaoRepository.existsById(TALHAO_ID)).thenReturn(true);
    }

    private Defensivo defensivo(Long id, String nome) {
        Defensivo outro = new Defensivo(nome, "Atrazina", 10);
        ReflectionTestUtils.setField(outro, "id", id);
        return outro;
    }

    private Aplicacao aplicacao(Long id, LocalDate dataAplicacao, Defensivo produto) {
        Aplicacao aplicacao = new Aplicacao(talhao, produto, gestor, dataAplicacao,
                produto.calcularDataLiberacao(dataAplicacao));
        ReflectionTestUtils.setField(aplicacao, "id", id);
        return aplicacao;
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