package org.example.api.mapper;

import org.example.api.dto.RessourceResponse;
import org.example.api.entity.Chambre;
import org.example.api.entity.Ressource;
import org.example.api.entity.Salle;
import org.springframework.stereotype.Component;

@Component
public class RessourceMapper {

    public RessourceResponse toResponse(Ressource ressource) {
        if (ressource instanceof Salle salle) {
            return new RessourceResponse(
                    salle.getId(),
                    "SALLE",
                    salle.getEtage(),
                    salle.getCapacite(),
                    salle.getDescription(),
                    salle.getNom(),
                    null
            );
        }
        if (ressource instanceof Chambre chambre) {
            return new RessourceResponse(
                    chambre.getId(),
                    "CHAMBRE",
                    chambre.getEtage(),
                    chambre.getCapacite(),
                    chambre.getDescription(),
                    null,
                    chambre.getNumero()
            );
        }
        throw new IllegalStateException("Type de ressource inconnu : " + ressource.getClass().getName());
    }
}
