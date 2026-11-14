package org.example.api.dto;

import jakarta.validation.constraints.NotNull;
import org.example.api.entity.StatutReservation;

public record StatutRequest(@NotNull StatutReservation statut) {
}
