package br.com.agrosafe.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.com.agrosafe.backend.aplicacao.Aplicacao;
import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.Colheita;
import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.lote.Lote;
import br.com.agrosafe.backend.lote.LoteRepository;
import br.com.agrosafe.backend.lote.LoteService;
import br.com.agrosafe.backend.lote.dto.LoteDetalheResponse;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.usuario.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/** US-34: consulta de lote. */
@ExtendWith(MockitoExtension.class)
class LoteServiceTest {

    private static final String CODIGO = "L-20261020-TESTE001";
    private static final LocalDate DATA_COLHEITA = LocalDate.of(2026, 10, 20);

    @Mock
    private LoteRepository loteRepository;

    @Mock
    private AplicacaoRepository aplicacaoRepository;

    @Mock
    private Usuario usuario;

    private LoteService service;
    private Talhao talhao;

    @BeforeEach
    void setUp() {
        service = new LoteService(loteRepository, aplicacaoRepository);

        talhao = new Talhao("A1", BigDecimal.TEN, "Soja");
        ReflectionTestUtils.setField(talhao, "id", 1L);

        Colheita colheita = new Colheita(
                talhao, usuario, DATA_COLHEITA, new BigDecimal("500.50"));

        // lenient: o teste de "lote inexistente" não usa este lote.
        lenient().when(loteRepository.findByCodigo(CODIGO))
                .thenReturn(Optional.of(new Lote(CODIGO, colheita, talhao)));
    }

    private Aplicacao aplicacao(String produto, String ativo, int carencia, LocalDate data) {
        return new Aplicacao(
                talhao,
                new Defensivo(produto, ativo, carencia),
                usuario,
                data,
                data.plusDays(carencia)
        );
    }

    @Test
    void consultar_devolveDadosDaColheitaEAplicacoesNaoCanceladas() {

        when(aplicacaoRepository.buscarAteDataColheita(1L, DATA_COLHEITA))
                .thenReturn(List.of(
                        aplicacao("Produto X", "Ativo X", 10, LocalDate.of(2026, 10, 5)),
                        aplicacao("Produto Y", "Ativo Y", 3, DATA_COLHEITA)
                ));

        LoteDetalheResponse resposta = service.consultar(CODIGO);

        assertThat(resposta.codigo()).isEqualTo(CODIGO);
        assertThat(resposta.talhaoId()).isEqualTo(1L);
        assertThat(resposta.talhaoCodigo()).isEqualTo("A1");
        assertThat(resposta.dataColheita()).isEqualTo(DATA_COLHEITA);
        assertThat(resposta.quantidade()).isEqualByComparingTo("500.50");

        assertThat(resposta.aplicacoes()).hasSize(2);
        assertThat(resposta.aplicacoes().get(0).defensivo()).isEqualTo("Produto X");
        assertThat(resposta.aplicacoes().get(0).principioAtivo()).isEqualTo("Ativo X");
        assertThat(resposta.aplicacoes().get(0).dataAplicacao())
                .isEqualTo(LocalDate.of(2026, 10, 5));
        assertThat(resposta.aplicacoes().get(0).dataLiberacao())
                .isEqualTo(LocalDate.of(2026, 10, 15));
        assertThat(resposta.aplicacoes().get(0).cancelada()).isFalse();

        assertThat(resposta.aplicacoesCanceladas()).isEmpty();
        assertThat(resposta.mensagem()).isNull();
    }

    @Test
    void consultar_mostraAplicacaoCanceladaEmSecaoSeparada() {

        Aplicacao cancelada = aplicacao("Produto C", "Ativo C", 5, LocalDate.of(2026, 10, 2));
        cancelada.cancelar("Aplicado no talhão errado", usuario, LocalDateTime.of(2026, 10, 3, 9, 0));

        when(aplicacaoRepository.buscarAteDataColheita(1L, DATA_COLHEITA))
                .thenReturn(List.of(
                        cancelada,
                        aplicacao("Produto X", "Ativo X", 10, LocalDate.of(2026, 10, 5))
                ));

        LoteDetalheResponse resposta = service.consultar(CODIGO);

        assertThat(resposta.aplicacoes()).hasSize(1);
        assertThat(resposta.aplicacoes().get(0).defensivo()).isEqualTo("Produto X");

        assertThat(resposta.aplicacoesCanceladas()).hasSize(1);
        assertThat(resposta.aplicacoesCanceladas().get(0).defensivo()).isEqualTo("Produto C");
        assertThat(resposta.aplicacoesCanceladas().get(0).cancelada()).isTrue();
        assertThat(resposta.aplicacoesCanceladas().get(0).motivoCancelamento())
                .isEqualTo("Aplicado no talhão errado");
    }

    @Test
    void consultar_semAplicacoes_informaQueNaoHaAplicacoesAnteriores() {

        when(aplicacaoRepository.buscarAteDataColheita(1L, DATA_COLHEITA))
                .thenReturn(List.of());

        LoteDetalheResponse resposta = service.consultar(CODIGO);

        assertThat(resposta.aplicacoes()).isEmpty();
        assertThat(resposta.aplicacoesCanceladas()).isEmpty();
        assertThat(resposta.mensagem())
                .isEqualTo("Não há aplicações anteriores a esta colheita.");
    }

    @Test
    void consultar_loteInexistente_lancaNaoEncontrado() {

        when(loteRepository.findByCodigo("L-NAO-EXISTE"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consultar("L-NAO-EXISTE"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Lote não encontrado.");

        verifyNoInteractions(aplicacaoRepository);
    }


    @Test
    void consultar_loteAtivo_retornaCancelamentoFalso() {

        when(aplicacaoRepository.buscarAteDataColheita(
                1L, DATA_COLHEITA))
                .thenReturn(List.of());

        LoteDetalheResponse resposta = service.consultar(CODIGO);

        assertThat(resposta.cancelado()).isFalse();
        assertThat(resposta.motivoCancelamento()).isNull();
    }

    @Test
    void consultar_loteCancelado_preservaDadosEMotivo() {

        Colheita colheita = new Colheita(
                talhao,
                usuario,
                DATA_COLHEITA,
                new BigDecimal("500.50")
        );

        colheita.cancelar(
                "Colheita registrada por engano",
                usuario,
                LocalDateTime.of(2026, 10, 20, 10, 0)
        );

        Lote lote = new Lote(CODIGO, colheita, talhao);

        when(loteRepository.findByCodigo(CODIGO))
                .thenReturn(Optional.of(lote));

        when(aplicacaoRepository.buscarAteDataColheita(
                1L, DATA_COLHEITA))
                .thenReturn(List.of(
                        aplicacao(
                                "Produto X",
                                "Ativo X",
                                10,
                                LocalDate.of(2026, 10, 5)
                        )
                ));

        LoteDetalheResponse resposta = service.consultar(CODIGO);

        assertThat(resposta.cancelado()).isTrue();

        assertThat(resposta.motivoCancelamento())
                .isEqualTo("Colheita registrada por engano");

        assertThat(resposta.codigo()).isEqualTo(CODIGO);

        assertThat(resposta.dataColheita())
                .isEqualTo(DATA_COLHEITA);

        assertThat(resposta.quantidade())
                .isEqualByComparingTo("500.50");

        assertThat(resposta.aplicacoes()).hasSize(1);

        assertThat(resposta.aplicacoes().get(0).defensivo())
                .isEqualTo("Produto X");
    }

}
