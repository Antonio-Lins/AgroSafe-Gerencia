package br.com.agrosafe.backend.controller;

import br.com.agrosafe.backend.usuario.Perfil;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.beans.factory.annotation.Qualifier;

import br.com.agrosafe.backend.aplicacao.AplicacaoRepository;
import br.com.agrosafe.backend.colheita.ColheitaRepository;
import br.com.agrosafe.backend.defensivo.Defensivo;
import br.com.agrosafe.backend.defensivo.DefensivoRepository;
import br.com.agrosafe.backend.lote.Lote;
import br.com.agrosafe.backend.lote.LoteRepository;
import br.com.agrosafe.backend.talhao.Talhao;
import br.com.agrosafe.backend.talhao.TalhaoRepository;

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@Transactional
class UsuarioDesativacaoIntegracaoTest {

    private static final String SENHA = "Senha@123";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TalhaoRepository talhaoRepository;

    @Autowired
    private DefensivoRepository defensivoRepository;

    @Autowired
    private AplicacaoRepository aplicacaoRepository;

    @Autowired
    private ColheitaRepository colheitaRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    @Qualifier("clock")
    private Clock clock;

    private MockMvc mockMvc;

    private Usuario gestor;
    private Usuario operador;
    private Usuario outroGestor;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        gestor = criarUsuario(
                "Gestor Teste",
                "desativacao.gestor@agrosafe.test",
                Perfil.GESTOR);

        operador = criarUsuario(
                "Operador Teste",
                "desativacao.operador@agrosafe.test",
                Perfil.OPERADOR);

        outroGestor = criarUsuario(
                "Outro Gestor",
                "desativacao.outrogestor@agrosafe.test",
                Perfil.GESTOR);
    }

    @Test
    @DisplayName("Gestor desativa um Operador sem excluir seu cadastro")
    void gestorDesativaOperador() throws Exception {
        MockHttpSession sessao = logar(gestor);
        long totalAntes = usuarioRepository.count();

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        operador.getId())
                        .session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(operador.getId()))
                .andExpect(jsonPath("$.ativo").value(false))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());

        Usuario usuario = buscarUsuario(operador.getId());

        assertThat(usuario.isAtivo()).isFalse();
        assertThat(usuario.getVersaoAutenticacao()).isEqualTo(1L);
        assertThat(usuarioRepository.count()).isEqualTo(totalAntes);
    }

    @Test
    @DisplayName("Gestor pode desativar outro Gestor")
    void gestorDesativaOutroGestor() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        outroGestor.getId())
                        .session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        assertThat(buscarUsuario(outroGestor.getId())
                .isAtivo()).isFalse();

        assertThat(buscarUsuario(gestor.getId())
                .isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Gestor não pode desativar a própria conta")
    void gestorNaoPodeSeDesativar() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        gestor.getId())
                        .session(sessao))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Não é possível desativar o próprio usuário."));

        assertThat(buscarUsuario(gestor.getId())
                .isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Operador não pode desativar usuários")
    void operadorNaoPodeDesativarUsuario() throws Exception {
        MockHttpSession sessao = logar(operador);

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        gestor.getId())
                        .session(sessao))
                .andExpect(status().isForbidden());

        assertThat(buscarUsuario(gestor.getId())
                .isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Requisição sem autenticação é recusada")
    void semLoginNaoPodeDesativarUsuario() throws Exception {
        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        operador.getId()))
                .andExpect(status().isUnauthorized());

        assertThat(buscarUsuario(operador.getId())
                .isAtivo()).isTrue();
    }

    @Test
    @DisplayName("Desativação de usuário inexistente retorna 404")
    void usuarioInexistenteRetorna404() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        Long.MAX_VALUE)
                        .session(sessao))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Desativar novamente não modifica a versão")
    void desativacaoEhIdempotente() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        operador.getId())
                        .session(sessao))
                .andExpect(status().isOk());

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        operador.getId())
                        .session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        Usuario usuario = buscarUsuario(operador.getId());

        assertThat(usuario.isAtivo()).isFalse();
        assertThat(usuario.getVersaoAutenticacao()).isEqualTo(1L);
    }

    @ParameterizedTest(name = "Registros cancelados: {0}")
    @ValueSource(booleans = {false, true})
    @DisplayName("Desativação preserva histórico, autoria e lote")
    void desativacaoPreservaHistoricoELote(
            boolean cancelarRegistros
    ) throws Exception {

        MockHttpSession sessaoAutor = logar(outroGestor);
        MockHttpSession sessaoGestor = logar(gestor);

        LocalDate hoje = LocalDate.now(clock);

        Talhao talhao = talhaoRepository.saveAndFlush(
                new Talhao(
                        "US31-HIST",
                        new BigDecimal("12.0"),
                        "Soja"));

        Defensivo defensivo = defensivoRepository.saveAndFlush(
                new Defensivo(
                        "Defensivo US31",
                        "Principio US31",
                        5));

        String aplicacaoJson = """
            {
                "talhaoId": %d,
                "defensivoId": %d,
                "dataAplicacao": "%s"
            }
            """.formatted(
                talhao.getId(),
                defensivo.getId(),
                hoje.minusDays(20));

        mockMvc.perform(post("/aplicacoes")
                        .session(sessaoAutor)
                        .contentType(APPLICATION_JSON)
                        .content(aplicacaoJson))
                .andExpect(status().isCreated());

        String colheitaJson = """
            {
                "talhaoId": %d,
                "dataColheita": "%s",
                "quantidade": 500
            }
            """.formatted(talhao.getId(), hoje);

        mockMvc.perform(post("/colheitas")
                        .session(sessaoAutor)
                        .contentType(APPLICATION_JSON)
                        .content(colheitaJson))
                .andExpect(status().isCreated());

        Long aplicacaoId = aplicacaoRepository
                .buscarHistoricoPorTalhao(talhao.getId())
                .getFirst()
                .getId();

        Long colheitaId = colheitaRepository
                .findByTalhaoId(talhao.getId())
                .getFirst()
                .getId();

        Lote lote = loteRepository
                .buscarPorTalhaoEPeriodo(
                        talhao.getId(), hoje, hoje)
                .getFirst();

        String codigoLote = lote.getCodigo();

        if (cancelarRegistros) {
            String motivoJson = """
                {
                    "motivo": "Cancelamento para teste da US-31"
                }
                """;

            mockMvc.perform(patch(
                            "/aplicacoes/{id}/cancelamento",
                            aplicacaoId)
                            .session(sessaoAutor)
                            .contentType(APPLICATION_JSON)
                            .content(motivoJson))
                    .andExpect(status().isOk());

            mockMvc.perform(patch(
                            "/colheitas/{id}/cancelamento",
                            colheitaId)
                            .session(sessaoAutor)
                            .contentType(APPLICATION_JSON)
                            .content(motivoJson))
                    .andExpect(status().isOk());
        }

        entityManager.flush();
        entityManager.clear();

        // Captura o histórico antes da desativação.
        String historicoAntes = mockMvc.perform(
                        get("/talhoes/{id}/historico", talhao.getId())
                                .session(sessaoGestor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].autorRegistro")
                        .value(outroGestor.getNome()))
                .andExpect(jsonPath("$[1].autorRegistro")
                        .value(outroGestor.getNome()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Captura os dados do lote antes da desativação.
        String loteAntes = mockMvc.perform(
                        get("/lotes/{codigo}", codigoLote)
                                .session(sessaoGestor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cancelado")
                        .value(cancelarRegistros))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Desativa o responsável pelos registros.
        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        outroGestor.getId())
                        .session(sessaoGestor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        entityManager.flush();
        entityManager.clear();

        // Consulta novamente o histórico.
        String historicoDepois = mockMvc.perform(
                        get("/talhoes/{id}/historico", talhao.getId())
                                .session(sessaoGestor))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Consulta novamente o lote.
        String loteDepois = mockMvc.perform(
                        get("/lotes/{codigo}", codigoLote)
                                .session(sessaoGestor))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertThat(historicoDepois).isEqualTo(historicoAntes);
        assertThat(loteDepois).isEqualTo(loteAntes);

        // Confirma a preservação das referências no banco.
        assertThat(aplicacaoRepository.findById(aplicacaoId)
                .orElseThrow().getUsuario().getId())
                .isEqualTo(outroGestor.getId());

        assertThat(colheitaRepository.findById(colheitaId)
                .orElseThrow().getUsuario().getId())
                .isEqualTo(outroGestor.getId());

        assertThat(buscarUsuario(outroGestor.getId())
                .isAtivo()).isFalse();
    }

    @Test
    @DisplayName("E-mail de usuário inativo continua reservado")
    void emailDeUsuarioInativoContinuaReservado()
            throws Exception {

        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        operador.getId())
                        .session(sessao))
                .andExpect(status().isOk());

        long totalAntes = usuarioRepository.count();

        String json = """
            {
                "nome": "Novo Operador",
                "email": "%s",
                "senha": "Senha@456",
                "perfil": "OPERADOR"
            }
            """.formatted(operador.getEmail());

        mockMvc.perform(post("/usuarios")
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());

        assertThat(usuarioRepository.count()).isEqualTo(totalAntes);

        assertThat(buscarUsuario(operador.getId())
                .isAtivo()).isFalse();
    }

    @Test
    @DisplayName("Desativação pela API invalida sessão do usuário")
    void desativacaoPelaApiInvalidaSessao()
            throws Exception {

        MockHttpSession sessaoGestor = logar(gestor);
        MockHttpSession sessaoOperador = logar(operador);

        // Confirma que a sessão estava funcionando.
        mockMvc.perform(get("/talhoes")
                        .session(sessaoOperador))
                .andExpect(status().isOk());

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        operador.getId())
                        .session(sessaoGestor))
                .andExpect(status().isOk());

        // A sessão anterior perde o acesso.
        mockMvc.perform(get("/talhoes")
                        .session(sessaoOperador))
                .andExpect(status().isUnauthorized());

        // O usuário também não consegue realizar novo login.
        String loginJson = """
            {
                "email": "%s",
                "senha": "%s"
            }
            """.formatted(operador.getEmail(), SENHA);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized());
    }

    private Usuario criarUsuario(
            String nome,
            String email,
            Perfil perfil
    ) {
        return usuarioRepository.saveAndFlush(
                new Usuario(
                        nome,
                        email,
                        passwordEncoder.encode(SENHA),
                        perfil));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id).orElseThrow();
    }

    private MockHttpSession logar(Usuario usuario)
            throws Exception {

        String json = """
                {
                    "email": "%s",
                    "senha": "%s"
                }
                """.formatted(usuario.getEmail(), SENHA);

        return (MockHttpSession) mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isOk())
                .andReturn()
                .getRequest()
                .getSession(false);
    }
}