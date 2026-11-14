package org.example.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RessourceRequest(
        @NotBlank String type,
        @NotNull Integer etage,
        @NotNull Integer capacite,
        String description,
        String nom,
        String numero
) {
}
