package org.example.api.dto;

import org.example.api.entity.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReservationResponse(
        Long id,
        LocalDate dateDebut,
        LocalDate dateFin,
        BigDecimal prixSejour,
        StatutReservation statut,
        List<RessourceResponse> ressources
) {
}
