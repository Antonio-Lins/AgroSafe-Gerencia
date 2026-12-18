package br.com.agrosafe.backend.security;

import br.com.agrosafe.backend.usuario.Usuario;
import br.com.agrosafe.backend.usuario.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carrega o usuário pelo e-mail para o Spring Security,
 * considerando seu perfil, estado e versão de autenticação.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository
                .findByEmailIgnoreCase(email.strip())
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuário não encontrado."));

        return new UsuarioAutenticado(usuario);
    }
}