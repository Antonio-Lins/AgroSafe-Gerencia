package br.com.agrosafe.backend.usuario.dto;

import br.com.agrosafe.backend.usuario.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioRequest(
        @NotBlank(message = "O nome é obrigatório") String nome,
        @NotBlank(message = "O e-mail é obrigatório") String email,
        @NotBlank(message = "A senha é obrigatória") String senha,
        @NotNull(message = "O perfil é obrigatório") Perfil perfil) {}