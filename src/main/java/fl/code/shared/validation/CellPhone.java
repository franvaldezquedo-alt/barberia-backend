package fl.code.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Celular peruano obligatorio: 9 dígitos y empieza con 9 (ejemplo: {@code 987654321}).
 *
 * <p>La regla vive aquí para no repetir el {@code @Pattern} en cada DTO:
 *
 * <pre>{@code
 * public record RegisterClientRequest(@CellPhone String phone, ...) {}
 * }</pre>
 */
@NotBlank
@Pattern(regexp = "^9\\d{8}$")
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface CellPhone {

  String message() default "El celular debe tener 9 dígitos y empezar con 9";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}