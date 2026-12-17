package br.com.agrosafe.backend.usuario.dto;

import br.com.agrosafe.backend.usuario.validacao.SenhaValida;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Informe um e-mail válido")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @SenhaValida
        String senha,

        // O padrão aceita vazio de propósito: "vazio" é responsabilidade do @NotBlank,
        // para a mensagem certa aparecer ("obrigatório" e não "inválido").
        @NotBlank(message = "O perfil é obrigatório")
        @Pattern(regexp = "GESTOR|OPERADOR|", message = "Perfil inválido. Use GESTOR ou OPERADOR")
        String perfil) {}