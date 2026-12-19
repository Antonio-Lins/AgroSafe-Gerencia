package br.com.agrosafe.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
                .andExpect(jsonPath("$.senhaHash").doesNotExist())
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.versaoAutenticacao").doesNotExist());

        Usuario salvo = usuarioRepository.findByEmailIgnoreCase("joao@fazenda.com").orElseThrow();
        assertThat(salvo.getPerfil()).isEqualTo(Perfil.OPERADOR);
        assertThat(salvo.isAtivo()).isTrue();
        assertThat(salvo.getVersaoAutenticacao()).isZero();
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

    private static String usuarioJson(String email, String senha, String perfil) {
        return """
                {"nome": "João Silva", "email": "%s", "senha": "%s", "perfil": "%s"}
                """.formatted(email, senha, perfil);
    }

    private void assertSenhaRecusada(String senha) throws Exception {
        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(usuarioJson("joao@fazenda.com", senha, "OPERADOR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha").value("A senha deve ter de 8 a 72 caracteres"))
                .andExpect(content().string(not(containsString(senha))));

        assertThat(usuarioRepository.findByEmailIgnoreCase("joao@fazenda.com")).isEmpty();
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-06: E-mail com formato inválido não salva (400)")
    void emailComFormatoInvalidoNaoSalva() throws Exception {
        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(usuarioJson("joao", "Senha@123", "OPERADOR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").value("Informe um e-mail válido"));

        assertThat(usuarioRepository.findByEmailIgnoreCase("joao")).isEmpty();
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-07: Senha com menos de 8 caracteres não salva e não é devolvida (400)")
    void senhaCurtaNaoSalva() throws Exception {
        assertSenhaRecusada("Ab@1234");
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-08: Senha com mais de 72 bytes não salva (400)")
    void senhaLongaNaoSalva() throws Exception {
        assertSenhaRecusada("a".repeat(73));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-09: Senha com acentos conta bytes, não caracteres (40 'ã' = 80 bytes)")
    void senhaComAcentosAcimaDoLimiteDeBytesNaoSalva() throws Exception {
        assertSenhaRecusada("ã".repeat(40));
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-10: Perfil inexistente não salva e indica o campo perfil (400)")
    void perfilInexistenteNaoSalva() throws Exception {
        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(usuarioJson("joao@fazenda.com", "Senha@123", "ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.perfil").value("Perfil inválido. Use GESTOR ou OPERADOR"));

        assertThat(usuarioRepository.findByEmailIgnoreCase("joao@fazenda.com")).isEmpty();
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-11: Senhas de exatamente 8 e 72 bytes são aceitas (201)")
    void senhasNosLimitesSaoAceitas() throws Exception {
        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(usuarioJson("limite8@fazenda.com", "Abcd@123", "OPERADOR")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(usuarioJson("limite72@fazenda.com", "a".repeat(72), "OPERADOR")))
                .andExpect(status().isCreated());

        assertThat(usuarioRepository.findByEmailIgnoreCase("limite8@fazenda.com")).isPresent();
        assertThat(usuarioRepository.findByEmailIgnoreCase("limite72@fazenda.com")).isPresent();
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-12: E-mail é gravado em minúsculas e não repete com outra caixa (409)")
    void emailEhNormalizadoEUnicoSemDiferenciarCaixa() throws Exception {
        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(usuarioJson("JOAO@FAZENDA.COM", "Senha@123", "OPERADOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("joao@fazenda.com"));

        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(usuarioJson("joao@fazenda.com", "Senha@123", "OPERADOR")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("E-mail já está em uso."));

        Usuario salvo = usuarioRepository.findByEmailIgnoreCase("joao@fazenda.com").orElseThrow();
        assertThat(salvo.getEmail()).isEqualTo("joao@fazenda.com");
    }

    @Test
    @WithMockUser(roles = "GESTOR")
    @DisplayName("CT-29-13: Gestor cadastrado consegue autenticar com a senha informada")
    void gestorCadastradoConsegueAutenticar() throws Exception {
        mockMvc.perform(post("/usuarios").contentType(APPLICATION_JSON)
                        .content(usuarioJson("novo.gestor@fazenda.com", "Gestor@456", "GESTOR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfil").value("GESTOR"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"email": "novo.gestor@fazenda.com", "senha": "Gestor@456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("novo.gestor@fazenda.com"))
                .andExpect(jsonPath("$.perfil").value("GESTOR"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

}