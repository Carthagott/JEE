package org.example.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.example.api.entity.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReservationRequest(
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull @PositiveOrZero BigDecimal prixSejour,
        StatutReservation statut,
        @NotNull @NotEmpty List<Long> ressourceIds
) {
}
