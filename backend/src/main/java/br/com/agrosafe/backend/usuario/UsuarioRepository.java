package br.com.agrosafe.backend.usuario;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    /** Usado pela carga inicial (US-04). */
    boolean existsByEmailIgnoreCase(String email);

    /**ativos e inativos, ordenados por nome (sem diferenciar maiúsculas) e depois por ID. */
    @Query("SELECT u FROM Usuario u ORDER BY LOWER(u.nome), u.id")
    List<Usuario> listarOrdenados();

    long countByPerfilAndAtivoTrue(Perfil perfil);

    /**
     * Bloqueio transacional compartilhado pelas operações
     * administrativas que alteram usuários existentes.
     */
    @Query(value = """
            SELECT id
            FROM usuarios
            ORDER BY id
            FETCH FIRST 1 ROW ONLY
            FOR UPDATE
            """, nativeQuery = true)
    Optional<Long> bloquearGestaoUsuarios();
}