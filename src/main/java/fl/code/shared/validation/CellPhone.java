package fl.code.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Celular peruano obligatorio. La regla vive aquí y no repetida en cada DTO. */
@NotBlank
@Pattern(regexp = "^9[0-9]{8}$")
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface CellPhone {

  String message() default "El celular debe tener 9 dígitos y empezar con 9";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
