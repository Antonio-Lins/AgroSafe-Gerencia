package br.com.agrosafe.backend.security;

import br.com.agrosafe.backend.usuario.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Verifica se a autenticação permanece válida de acordo
 * com o estado atual do usuário no banco de dados.
 */
public class SessaoUsuarioFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;

    private final SecurityContextLogoutHandler logoutHandler =
            new SecurityContextLogoutHandler();

    public SessaoUsuarioFilter(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao != null
                && autenticacao.isAuthenticated()
                && autenticacao.getPrincipal()
                instanceof UsuarioAutenticado autenticado) {

            boolean sessaoValida = usuarioRepository
                    .findById(autenticado.getUsuarioId())
                    .filter(usuario -> usuario.isAtivo())
                    .filter(usuario ->
                            usuario.getVersaoAutenticacao()
                                    == autenticado.getVersaoAutenticacao())
                    .filter(usuario ->
                            usuario.getEmail().equals(autenticado.getUsername()))
                    .filter(usuario ->
                            autenticado.getAuthorities().contains(
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + usuario.getPerfil().name())))
                    .isPresent();

            if (!sessaoValida) {
                logoutHandler.logout(request, response, autenticacao);
            }
        }

        filterChain.doFilter(request, response);
    }
}