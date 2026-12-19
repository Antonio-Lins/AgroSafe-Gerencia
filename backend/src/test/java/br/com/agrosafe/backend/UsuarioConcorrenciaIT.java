package br.com.agrosafe.backend;

import br.com.agrosafe.backend.security.UsuarioAutenticado;
import br.com.agrosafe.backend.shared.exception.BusinessException;
import br.com.agrosafe.backend.usuario.Perfil;
import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;
import br.com.agrosafe.backend.usuario.UsuarioService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("migrationtest")
class UsuarioConcorrenciaIT {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Usuario gestorA;
    private Usuario gestorB;

    private long gestoresAtivosAntes;

    @BeforeEach
    void setUp() {
        String banco = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class);

        assertThat(banco)
                .isEqualTo("agrosafe_migration_test");

        gestoresAtivosAntes = usuarioRepository
                .countByPerfilAndAtivoTrue(Perfil.GESTOR);

        String identificador = UUID.randomUUID().toString();

        gestorA = usuarioRepository.saveAndFlush(
                new Usuario(
                        "Gestor Concorrencia A",
                        "a-" + identificador + "@agrosafe.test",
                        passwordEncoder.encode("Senha@123"),
                        Perfil.GESTOR));

        gestorB = usuarioRepository.saveAndFlush(
                new Usuario(
                        "Gestor Concorrencia B",
                        "b-" + identificador + "@agrosafe.test",
                        passwordEncoder.encode("Senha@123"),
                        Perfil.GESTOR));
    }

    @Test
    @DisplayName("Desativações concorrentes preservam um dos Gestores")
    void desativacoesConcorrentesPreservamGestor()
            throws Exception {

        UsuarioAutenticado autenticacaoA =
                new UsuarioAutenticado(gestorA);

        UsuarioAutenticado autenticacaoB =
                new UsuarioAutenticado(gestorB);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch preparados = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);

        try {
            Future<HttpStatus> resultadoA = executor.submit(() ->
                    tentarDesativar(
                            gestorB.getId(),
                            autenticacaoA,
                            preparados,
                            iniciar));

            Future<HttpStatus> resultadoB = executor.submit(() ->
                    tentarDesativar(
                            gestorA.getId(),
                            autenticacaoB,
                            preparados,
                            iniciar));

            assertThat(preparados.await(10, TimeUnit.SECONDS))
                    .isTrue();

            iniciar.countDown();

            HttpStatus statusA =
                    resultadoA.get(20, TimeUnit.SECONDS);

            HttpStatus statusB =
                    resultadoB.get(20, TimeUnit.SECONDS);

            assertThat(java.util.List.of(statusA, statusB))
                    .containsExactlyInAnyOrder(
                            HttpStatus.OK,
                            HttpStatus.UNAUTHORIZED);

            Usuario atualA = usuarioRepository
                    .findById(gestorA.getId())
                    .orElseThrow();

            Usuario atualB = usuarioRepository
                    .findById(gestorB.getId())
                    .orElseThrow();

            assertThat(atualA.isAtivo())
                    .isNotEqualTo(atualB.isAtivo());

            assertThat(atualA.getVersaoAutenticacao()
                    + atualB.getVersaoAutenticacao())
                    .isEqualTo(1L);

            assertThat(usuarioRepository
                    .countByPerfilAndAtivoTrue(Perfil.GESTOR))
                    .isEqualTo(gestoresAtivosAntes + 1);

        } finally {
            iniciar.countDown();
            executor.shutdownNow();

            assertThat(executor.awaitTermination(
                    30, TimeUnit.SECONDS)).isTrue();
        }
    }

    private HttpStatus tentarDesativar(
            Long usuarioId,
            UsuarioAutenticado autenticado,
            CountDownLatch preparados,
            CountDownLatch iniciar
    ) throws InterruptedException {

        preparados.countDown();

        if (!iniciar.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "Tempo excedido para iniciar o teste.");
        }

        try {
            usuarioService.desativar(usuarioId, autenticado);
            return HttpStatus.OK;

        } catch (BusinessException ex) {
            return ex.getStatus();
        }
    }

    @AfterEach
    void limparDados() {
        if (gestorA != null) {
            usuarioRepository.deleteById(gestorA.getId());
        }

        if (gestorB != null) {
            usuarioRepository.deleteById(gestorB.getId());
        }
    }
}