package br.com.agrosafe.backend.usuario;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.agrosafe.backend.auth.dto.UsuarioResponse;
import br.com.agrosafe.backend.shared.exception.BusinessException;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.usuario.dto.UsuarioRequest;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email.strip())
                .map(UsuarioResponse::de)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("E-mail já está em uso.", HttpStatus.CONFLICT);
        }

        Usuario usuario = new Usuario(
                request.nome().strip(),
                email,
                passwordEncoder.encode(request.senha()),
                Perfil.valueOf(request.perfil()));

        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }
}