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