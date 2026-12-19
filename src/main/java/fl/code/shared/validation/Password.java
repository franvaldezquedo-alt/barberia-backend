package fl.code.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Contraseña nueva válida: obligatoria y de 8 a 72 caracteres.
 *
 * <p>El máximo de 72 viene de BCrypt, que ignora lo que pase de 72 bytes.
 * Úsala solo al crear o cambiar contraseñas; en el login basta con {@code @NotBlank},
 * para no revelar la política de contraseñas a quien intenta adivinar.
 */
@NotBlank
@Size(min = 8, max = 72)
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface Password {

  String message() default "La contraseña debe tener entre 8 y 72 caracteres";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}