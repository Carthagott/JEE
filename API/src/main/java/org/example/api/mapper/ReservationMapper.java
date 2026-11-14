package org.example.api.mapper;

import org.example.api.dto.ReservationResponse;
import org.example.api.entity.Reservation;
import org.example.api.entity.Ressource;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Component
public class ReservationMapper {

    private final RessourceMapper ressourceMapper;

    public ReservationMapper(RessourceMapper ressourceMapper) {
        this.ressourceMapper = ressourceMapper;
    }

    public ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getPrixSejour(),
                reservation.getStatut(),
                reservation.getRessources().stream()
                        .sorted(Comparator.comparing(Ressource::getId))
                        .map(ressourceMapper::toResponse)
                        .toList()
        );
    }
}
