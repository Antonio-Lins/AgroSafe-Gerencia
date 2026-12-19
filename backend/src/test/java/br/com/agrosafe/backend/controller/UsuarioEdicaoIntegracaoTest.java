package br.com.agrosafe.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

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

import br.com.agrosafe.backend.usuario.Perfil;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

/**
 * US-30 (Editar usuário): o Gestor altera nome, e-mail e perfil;
 * campos obrigatórios e e-mail único são validados e o Operador não tem acesso.
 *
 * Os IDs CT-30-xx correspondem ao plano de testes da US-30.
 */
@SpringBootTest
@Transactional
class UsuarioEdicaoIntegracaoTest {

    private static final String SENHA = "Senha@123";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    private Usuario gestor;
    private Usuario operador;
    private Usuario outroOperador;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        gestor = criarUsuario(
                "Gestor Teste",
                "edicao.gestor@agrosafe.test",
                Perfil.GESTOR);

        operador = criarUsuario(
                "Operador Teste",
                "edicao.operador@agrosafe.test",
                Perfil.OPERADOR);

        outroOperador = criarUsuario(
                "Outro Operador",
                "edicao.outro@agrosafe.test",
                Perfil.OPERADOR);
    }

    @Test
    @DisplayName("CT-30-01: Gestor altera nome e perfil, a alteração é salva e a listagem mostra os novos dados")
    void gestorEditaNomeEPerfil() throws Exception {
        MockHttpSession sessao = logar(gestor);
        String hashAntes = operador.getSenhaHash();

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json("  Operador Promovido  ",
                                operador.getEmail(), "GESTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(operador.getId()))
                .andExpect(jsonPath("$.nome").value("Operador Promovido"))
                .andExpect(jsonPath("$.email").value(operador.getEmail()))
                .andExpect(jsonPath("$.perfil").value("GESTOR"))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());

        Usuario salvo = buscar(operador.getId());
        assertThat(salvo.getNome()).isEqualTo("Operador Promovido");
        assertThat(salvo.getPerfil()).isEqualTo(Perfil.GESTOR);
        assertThat(salvo.getSenhaHash()).isEqualTo(hashAntes);

        mockMvc.perform(get("/usuarios").session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)].nome", operador.getId())
                        .value("Operador Promovido"))
                .andExpect(jsonPath("$[?(@.id == %d)].perfil", operador.getId())
                        .value("GESTOR"));
    }

    @Test
    @DisplayName("CT-30-02: Gestor altera o e-mail para um endereço livre (normalizado em minúsculas)")
    void gestorAlteraEmail() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json(operador.getNome(),
                                "Novo.Email@Agrosafe.Test", "OPERADOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("novo.email@agrosafe.test"));

        assertThat(buscar(operador.getId()).getEmail())
                .isEqualTo("novo.email@agrosafe.test");
    }

    @Test
    @DisplayName("CT-30-03: Manter o próprio e-mail ao editar não conta como e-mail em uso")
    void manterOProprioEmailEhPermitido() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json("Novo Nome",
                                operador.getEmail().toUpperCase(), "OPERADOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Novo Nome"))
                .andExpect(jsonPath("$.email").value(operador.getEmail()));
    }

    @Test
    @DisplayName("CT-30-04: Campos obrigatórios vazios não salvam e indicam cada campo (400)")
    void camposObrigatoriosVaziosNaoSalvam() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"nome": "", "email": "", "perfil": null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").value("O nome é obrigatório"))
                .andExpect(jsonPath("$.campos.email").value("O e-mail é obrigatório"))
                .andExpect(jsonPath("$.campos.perfil").value("O perfil é obrigatório"));

        Usuario intacto = buscar(operador.getId());
        assertThat(intacto.getNome()).isEqualTo("Operador Teste");
        assertThat(intacto.getEmail()).isEqualTo("edicao.operador@agrosafe.test");
        assertThat(intacto.getPerfil()).isEqualTo(Perfil.OPERADOR);
    }

    @Test
    @DisplayName("CT-30-05: E-mail com formato inválido e perfil inexistente não salvam (400)")
    void formatoInvalidoNaoSalva() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json("Nome", "joao", "ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").value("Informe um e-mail válido"))
                .andExpect(jsonPath("$.campos.perfil")
                        .value("Perfil inválido. Use GESTOR ou OPERADOR"));

        assertThat(buscar(operador.getId()).getPerfil()).isEqualTo(Perfil.OPERADOR);
    }

    @Test
    @DisplayName("CT-30-06: E-mail de outro usuário não salva e informa que está em uso (409)")
    void emailDeOutroUsuarioNaoSalva() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json("Operador Teste",
                                outroOperador.getEmail().toUpperCase(), "OPERADOR")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("E-mail já está em uso."));

        assertThat(buscar(operador.getId()).getEmail())
                .isEqualTo("edicao.operador@agrosafe.test");
    }

    @Test
    @DisplayName("CT-30-07: Operador não edita usuário (403) e nada é alterado")
    void operadorNaoEditaUsuario() throws Exception {
        MockHttpSession sessao = logar(operador);

        mockMvc.perform(put("/usuarios/{id}", outroOperador.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json("Invasor", "invasor@agrosafe.test", "GESTOR")))
                .andExpect(status().isForbidden());

        Usuario intacto = buscar(outroOperador.getId());
        assertThat(intacto.getNome()).isEqualTo("Outro Operador");
        assertThat(intacto.getPerfil()).isEqualTo(Perfil.OPERADOR);
    }

    @Test
    @DisplayName("CT-30-08: Sem login não edita usuário (401)")
    void semLoginNaoEditaUsuario() throws Exception {
        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .contentType(APPLICATION_JSON)
                        .content(json("Nome", "x@agrosafe.test", "OPERADOR")))
                .andExpect(status().isUnauthorized());

        assertThat(buscar(operador.getId()).getNome()).isEqualTo("Operador Teste");
    }

    @Test
    @DisplayName("CT-30-09: Usuário inexistente retorna 404")
    void usuarioInexistenteRetorna404() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(put("/usuarios/{id}", Long.MAX_VALUE)
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json("Nome", "x@agrosafe.test", "OPERADOR")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("CT-30-10: Gestor não altera o próprio perfil, mas pode alterar o próprio nome")
    void gestorNaoAlteraOProprioPerfil() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(put("/usuarios/{id}", gestor.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json(gestor.getNome(), gestor.getEmail(), "OPERADOR")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail")
                        .value("Não é possível alterar o próprio perfil."));

        assertThat(buscar(gestor.getId()).getPerfil()).isEqualTo(Perfil.GESTOR);

        mockMvc.perform(put("/usuarios/{id}", gestor.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json("Gestor Renomeado", gestor.getEmail(), "GESTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Gestor Renomeado"));

        // Só o nome mudou: a sessão do próprio Gestor continua válida.
        mockMvc.perform(get("/usuarios").session(sessao))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("CT-30-11: Mudar o perfil encerra as sessões abertas do usuário editado")
    void mudarPerfilInvalidaSessaoDoUsuarioEditado() throws Exception {
        MockHttpSession sessaoGestor = logar(gestor);
        MockHttpSession sessaoOperador = logar(operador);

        mockMvc.perform(get("/talhoes").session(sessaoOperador))
                .andExpect(status().isOk());

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessaoGestor)
                        .contentType(APPLICATION_JSON)
                        .content(json(operador.getNome(), operador.getEmail(), "GESTOR")))
                .andExpect(status().isOk());

        assertThat(buscar(operador.getId()).getVersaoAutenticacao()).isEqualTo(1L);

        mockMvc.perform(get("/talhoes").session(sessaoOperador))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("CT-30-12: Mudar só o nome não encerra a sessão do usuário editado")
    void mudarSoONomeMantemSessao() throws Exception {
        MockHttpSession sessaoGestor = logar(gestor);
        MockHttpSession sessaoOperador = logar(operador);

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessaoGestor)
                        .contentType(APPLICATION_JSON)
                        .content(json("Só o Nome Mudou", operador.getEmail(), "OPERADOR")))
                .andExpect(status().isOk());

        assertThat(buscar(operador.getId()).getVersaoAutenticacao()).isZero();

        mockMvc.perform(get("/talhoes").session(sessaoOperador))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Usuário inativo não pode ser editado")
    void usuarioInativoNaoPodeSerEditado() throws Exception {
        MockHttpSession sessao = logar(gestor);

        mockMvc.perform(patch(
                        "/usuarios/{id}/desativacao",
                        operador.getId())
                        .session(sessao))
                .andExpect(status().isOk());

        mockMvc.perform(put("/usuarios/{id}", operador.getId())
                        .session(sessao)
                        .contentType(APPLICATION_JSON)
                        .content(json(
                                "Nome Alterado",
                                "novo.email@agrosafe.test",
                                "GESTOR")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Não é possível editar um usuário inativo."));

        Usuario salvo = buscar(operador.getId());

        assertThat(salvo.getNome()).isEqualTo("Operador Teste");
        assertThat(salvo.getEmail())
                .isEqualTo("edicao.operador@agrosafe.test");
        assertThat(salvo.getPerfil()).isEqualTo(Perfil.OPERADOR);
        assertThat(salvo.isAtivo()).isFalse();
        assertThat(salvo.getVersaoAutenticacao()).isEqualTo(1L);
    }

    private static String json(String nome, String email, String perfil) {
        return """
                {"nome": "%s", "email": "%s", "perfil": "%s"}
                """.formatted(nome, email, perfil);
    }

    private Usuario criarUsuario(String nome, String email, Perfil perfil) {
        return usuarioRepository.saveAndFlush(
                new Usuario(nome, email, passwordEncoder.encode(SENHA), perfil));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id).orElseThrow();
    }

    private MockHttpSession logar(Usuario usuario) throws Exception {
        String json = """
                {"email": "%s", "senha": "%s"}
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