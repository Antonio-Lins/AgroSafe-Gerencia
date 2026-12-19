package br.com.agrosafe.backend.usuario;
import java.util.Locale;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import br.com.agrosafe.backend.auth.dto.UsuarioResponse;
import br.com.agrosafe.backend.shared.exception.BusinessException;
import br.com.agrosafe.backend.shared.exception.ResourceNotFoundException;
import br.com.agrosafe.backend.usuario.dto.UsuarioEdicaoRequest;
import br.com.agrosafe.backend.usuario.dto.UsuarioRequest;
import br.com.agrosafe.backend.security.UsuarioAutenticado;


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

    /** lista usuários ativos e inativos, sem expor senha ou hash. */
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.listarOrdenados().stream()
                .map(UsuarioResponse::de)
                .toList();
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

    /**
     * US-30: edita nome, e-mail e perfil. Usa o mesmo bloqueio das demais
     * operações administrativas e revalida o Gestor que executa a ação.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UsuarioResponse editar(
            Long id,
            UsuarioEdicaoRequest request,
            UsuarioAutenticado autenticado
    ) {
        Usuario executor = bloquearERevalidarGestor(autenticado);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuário não encontrado."));

        if (!usuario.isAtivo()) {
            throw new BusinessException(
                    "Não é possível editar um usuário inativo.",
                    HttpStatus.CONFLICT);
        }

        String nome = request.nome().strip();
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        Perfil perfil = Perfil.valueOf(request.perfil());

        // O e-mail é único entre todos (ativos e inativos); manter o próprio é permitido.
        usuarioRepository.findByEmailIgnoreCase(email)
                .filter(outro -> !outro.getId().equals(usuario.getId()))
                .ifPresent(outro -> {
                    throw new BusinessException(
                            "E-mail já está em uso.",
                            HttpStatus.CONFLICT);
                });

        // Impede o Gestor de rebaixar a si mesmo; assim sempre sobra um Gestor ativo.
        if (perfil != usuario.getPerfil()
                && usuario.getId().equals(executor.getId())) {
            throw new BusinessException(
                    "Não é possível alterar o próprio perfil.");
        }

        usuario.atualizar(nome, email, perfil);

        return UsuarioResponse.de(
                usuarioRepository.saveAndFlush(usuario));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UsuarioResponse desativar(
            Long id,
            UsuarioAutenticado autenticado
    ) {
        Usuario executor = bloquearERevalidarGestor(autenticado);

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuário não encontrado."));

        if (usuario.getId().equals(executor.getId())) {
            throw new BusinessException(
                    "Não é possível desativar o próprio usuário.",
                    HttpStatus.CONFLICT);
        }

        // Desativação idempotente.
        if (!usuario.isAtivo()) {
            return UsuarioResponse.de(usuario);
        }

        if (usuario.getPerfil() == Perfil.GESTOR
                && usuarioRepository.countByPerfilAndAtivoTrue(
                Perfil.GESTOR) <= 1) {

            throw new BusinessException(
                    "Não é possível desativar o último Gestor ativo.",
                    HttpStatus.CONFLICT);
        }

        usuario.desativar();

        return UsuarioResponse.de(
                usuarioRepository.save(usuario));
    }

    private Usuario bloquearERevalidarGestor(
            UsuarioAutenticado autenticado
    ) {
        if (autenticado == null) {
            throw new BusinessException(
                    "Autenticação inválida.",
                    HttpStatus.UNAUTHORIZED);
        }

        usuarioRepository.bloquearGestaoUsuarios()
                .orElseThrow(() -> new BusinessException(
                        "Não há usuários cadastrados.",
                        HttpStatus.UNAUTHORIZED));

        Usuario executor = usuarioRepository
                .findById(autenticado.getUsuarioId())
                .orElseThrow(() -> new BusinessException(
                        "Sessão inválida.",
                        HttpStatus.UNAUTHORIZED));

        if (!executor.isAtivo()
                || executor.getVersaoAutenticacao()
                != autenticado.getVersaoAutenticacao()
                || !executor.getEmail()
                .equals(autenticado.getUsername())) {

            throw new BusinessException(
                    "Sessão inválida.",
                    HttpStatus.UNAUTHORIZED);
        }

        if (executor.getPerfil() != Perfil.GESTOR) {
            throw new BusinessException(
                    "Apenas Gestores podem realizar esta operação.",
                    HttpStatus.FORBIDDEN);
        }

        return executor;
    }
}