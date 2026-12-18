package fl.code.modules.appointment.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record CreateAppointmentRequest(
      @NotNull @Positive Long barberId,
      @NotNull @Positive Long serviceId,
      @NotNull OffsetDateTime startAt,
      @NotBlank @Size(max = 100) String guestName,
      @NotBlank @Pattern(regexp = "^9[0-9]{8}$") String guestPhone
) {}
