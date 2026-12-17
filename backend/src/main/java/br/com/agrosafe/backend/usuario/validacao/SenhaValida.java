package br.com.agrosafe.backend.usuario.validacao;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Senha com no mínimo 8 e no máximo 72 bytes em UTF-8 (limite do BCrypt). */
@Documented
@Constraint(validatedBy = SenhaValidaValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SenhaValida {

    String message() default "A senha deve ter de 8 a 72 caracteres";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}