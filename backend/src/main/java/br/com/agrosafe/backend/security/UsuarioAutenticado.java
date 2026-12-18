package br.com.agrosafe.backend.security;

import br.com.agrosafe.backend.usuario.Usuario;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

/**
 * Representa os dados de autenticação do usuário no momento do login.
 */
public class UsuarioAutenticado extends User {

    private final Long usuarioId;
    private final long versaoAutenticacao;

    public UsuarioAutenticado(Usuario usuario) {
        super(
                usuario.getEmail(),
                usuario.getSenhaHash(),
                usuario.isAtivo(),
                true,
                true,
                true,
                List.of(new SimpleGrantedAuthority(
                        "ROLE_" + usuario.getPerfil().name()))
        );

        this.usuarioId = usuario.getId();
        this.versaoAutenticacao = usuario.getVersaoAutenticacao();
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public long getVersaoAutenticacao() {
        return versaoAutenticacao;
    }
}