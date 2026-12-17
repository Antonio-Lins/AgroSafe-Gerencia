package br.com.agrosafe.backend.usuario.validacao;

import java.nio.charset.StandardCharsets;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class SenhaValidaValidator implements ConstraintValidator<SenhaValida, String> {

    private static final int MINIMO_BYTES = 8;
    private static final int MAXIMO_BYTES = 72;

    @Override
    public boolean isValid(String senha, ConstraintValidatorContext contexto) {
        // Senha ausente ou em branco já é recusada por @NotBlank, com a mensagem de "obrigatória".
        if (senha == null || senha.isBlank()) {
            return true;
        }
        int bytes = senha.getBytes(StandardCharsets.UTF_8).length;
        return bytes >= MINIMO_BYTES && bytes <= MAXIMO_BYTES;
    }
}