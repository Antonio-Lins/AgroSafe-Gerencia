package br.com.agrosafe.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import br.com.agrosafe.backend.usuario.Perfil;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

/**
 * US-32 (Listar usuários): o Gestor consulta quem tem acesso e com qual perfil.
 *
 * Os IDs CT-32-xx correspondem ao plano de testes da US-32.
 */
@SpringBootTest
@Transactional
class UsuarioListagemIntegracaoTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    private Usuario salvar(String nome, String email, Perfil perfil) {
        return usuarioRepository.save(new Usuario(nome, email, "$2a$10$hashDeTeste", perfil));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-32-01: Gestor lista usuários com nome, e-mail, perfil e situação")
    void gestorListaUsuarios() throws Exception {
        salvar("Ana Souza", "ana@fazenda.com", Perfil.OPERADOR);

        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.email == 'ana@fazenda.com')].nome").value("Ana Souza"))
                .andExpect(jsonPath("$[?(@.email == 'ana@fazenda.com')].perfil").value("OPERADOR"))
                .andExpect(jsonPath("$[?(@.email == 'ana@fazenda.com')].ativo").value(true))
                .andExpect(jsonPath("$[?(@.email == 'ana@fazenda.com')].id").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-32-02: a resposta nunca expõe senha nem hash")
    void respostaNaoExpoeSenhaNemHash() throws Exception {
        salvar("Ana Souza", "ana@fazenda.com", Perfil.OPERADOR);

        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].senha").doesNotExist())
                .andExpect(jsonPath("$[0].senhaHash").doesNotExist())
                .andExpect(jsonPath("$[0].versaoAutenticacao").doesNotExist())
                .andExpect(content().string(not(containsString("hashDeTeste"))));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-32-03: lista ordenada por nome (sem diferenciar maiúsculas) e depois por ID")
    void listaOrdenadaPorNomeEId() throws Exception {
        salvar("zeca Lima", "zeca@fazenda.com", Perfil.OPERADOR);
        salvar("Bruno Dias", "bruno1@fazenda.com", Perfil.OPERADOR);
        salvar("Bruno Dias", "bruno2@fazenda.com", Perfil.GESTOR);
        salvar("abel Costa", "abel@fazenda.com", Perfil.OPERADOR);

        String corpo = mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        List<String> emails = JsonPath.read(corpo, "$[*].email");
        List<String> nossos = emails.stream()
                .filter(e -> List.of("abel@fazenda.com", "bruno1@fazenda.com",
                        "bruno2@fazenda.com", "zeca@fazenda.com").contains(e))
                .toList();

        assertThat(nossos).containsExactly(
                "abel@fazenda.com", "bruno1@fazenda.com", "bruno2@fazenda.com", "zeca@fazenda.com");
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-32-04: usuários inativos também são listados, com ativo = false")
    void listaUsuariosInativos() throws Exception {
        Usuario inativo = salvar("Carla Reis", "carla@fazenda.com", Perfil.OPERADOR);
        inativo.desativar();
        usuarioRepository.save(inativo);

        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.email == 'carla@fazenda.com')].ativo").value(false));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-32-05: Gestor aparece na própria listagem com o perfil GESTOR")
    void gestorApareceNaListagem() throws Exception {
        salvar("Gestor Único", "unico@fazenda.com", Perfil.GESTOR);

        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.email == 'unico@fazenda.com')].perfil").value("GESTOR"));
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("CT-32-06: Operador não pode listar usuários (403)")
    void operadorNaoListaUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CT-32-07: sem login a listagem responde 401")
    void semLoginNaoListaUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isUnauthorized());
    }
}