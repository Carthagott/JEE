package org.example.api.dto;

public record RessourceResponse(
        Long id,
        String type,
        Integer etage,
        Integer capacite,
        String description,
        String nom,
        String numero
) {
}
