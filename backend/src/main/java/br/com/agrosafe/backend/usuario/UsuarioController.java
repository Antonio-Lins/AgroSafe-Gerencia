package br.com.agrosafe.backend.usuario;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;

import br.com.agrosafe.backend.auth.dto.UsuarioResponse;
import br.com.agrosafe.backend.usuario.dto.UsuarioEdicaoRequest;
import br.com.agrosafe.backend.usuario.dto.UsuarioRequest;
import br.com.agrosafe.backend.security.UsuarioAutenticado;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('GESTOR')")
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('GESTOR')")
    public UsuarioResponse criar(@Valid @RequestBody UsuarioRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('GESTOR')")
    public UsuarioResponse editar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioEdicaoRequest request,
            @AuthenticationPrincipal UsuarioAutenticado autenticado
    ) {
        return service.editar(id, request, autenticado);
    }

    @PatchMapping("/{id}/desativacao")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('GESTOR')")
    public UsuarioResponse desativar(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioAutenticado autenticado
    ) {
        return service.desativar(id, autenticado);
    }
}