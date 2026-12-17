package br.com.agrosafe.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import br.com.agrosafe.backend.usuario.Perfil;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;

/**
 * US-29 (Cadastrar usuário): o Gestor cadastra usuários com perfil,
 * a senha é guardada em hash (RNF03) e o e-mail é único.
 *
 * Os IDs CT-29-xx correspondem ao plano de testes da US-29.
 */
@SpringBootTest
@Transactional
class UsuarioCadastroIntegracaoTest {

    private static final String USUARIO_JSON =
            """
            {"nome": "João Silva", "email": "joao@fazenda.com", "senha": "Senha@123", "perfil": "OPERADOR"}
            """;

    private static final String USUARIO_VAZIO_JSON =
            """
            {"nome": "", "email": "", "senha": "", "perfil": null}
            """;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-01: Gestor cadastra usuário com sucesso e a senha é salva em hash")
    void gestorCadastraUsuarioComSucesso() throws Exception {
        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON).content(USUARIO_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao@fazenda.com"))
                .andExpect(jsonPath("$.perfil").value("OPERADOR"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());

        Usuario salvo = usuarioRepository.findByEmailIgnoreCase("joao@fazenda.com").orElseThrow();
        assertThat(salvo.getPerfil()).isEqualTo(Perfil.OPERADOR);
        assertThat(salvo.getSenhaHash()).isNotEqualTo("Senha@123");
        assertThat(passwordEncoder.matches("Senha@123", salvo.getSenhaHash())).isTrue();
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-02: Campos obrigatórios vazios não salvam e indicam cada campo (400)")
    void camposObrigatoriosVaziosNaoSalvam() throws Exception {
        long totalAntes = usuarioRepository.count();

        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON).content(USUARIO_VAZIO_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").value("O nome é obrigatório"))
                .andExpect(jsonPath("$.campos.email").value("O e-mail é obrigatório"))
                .andExpect(jsonPath("$.campos.senha").value("A senha é obrigatória"))
                .andExpect(jsonPath("$.campos.perfil").value("O perfil é obrigatório"));

        assertThat(usuarioRepository.count()).isEqualTo(totalAntes);
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-03: E-mail já existente não salva e informa que está em uso (409)")
    void emailDuplicadoNaoSalva() throws Exception {
        usuarioRepository.save(new Usuario(
                "João Existente",
                "joao@fazenda.com",
                passwordEncoder.encode("Outra@123"),
                Perfil.OPERADOR));
        long totalAntes = usuarioRepository.count();

        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON).content(USUARIO_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("E-mail já está em uso."));

        assertThat(usuarioRepository.count()).isEqualTo(totalAntes);
    }

    @Test
    @WithMockUser(roles = "OPERADOR")
    @DisplayName("CT-29-04: Operador não cadastra usuário (403) e nada é gravado")
    void operadorNaoCadastraUsuario() throws Exception {
        long totalAntes = usuarioRepository.count();

        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON).content(USUARIO_JSON))
                .andExpect(status().isForbidden());

        assertThat(usuarioRepository.findByEmailIgnoreCase("joao@fazenda.com")).isEmpty();
        assertThat(usuarioRepository.count()).isEqualTo(totalAntes);
    }

    @Test
    @DisplayName("CT-29-05: Sem login não cadastra usuário (401) e nada é gravado")
    void semLoginNaoCadastraUsuario() throws Exception {
        long totalAntes = usuarioRepository.count();

        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON).content(USUARIO_JSON))
                .andExpect(status().isUnauthorized());

        assertThat(usuarioRepository.findByEmailIgnoreCase("joao@fazenda.com")).isEmpty();
        assertThat(usuarioRepository.count()).isEqualTo(totalAntes);
    }

}