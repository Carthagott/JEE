package org.example.api.web;

import org.example.api.dto.RessourceRequest;
import org.example.api.dto.RessourceResponse;
import org.example.api.model.ChambreVue;
import org.example.api.model.SalleVue;
import org.example.api.service.RessourceService;

import java.util.HashMap;
import java.util.Map;

/**
 * Pont temporaire entre les ecrans Thymeleaf et l'API JPA.
 * Les champs propres au front (prix, statut, equipements, type detaille)
 * sont stockes dans la colonne description de Ressource.
 */
public final class FrontRessourceAdapter {

    private static final String SEPARATOR = "\\|";

    private FrontRessourceAdapter() {
    }

    public static ChambreVue toChambre(RessourceResponse ressource) {
        Map<String, String> champs = decode(ressource.description());
        ChambreVue vue = new ChambreVue();
        vue.setId(ressource.id() == null ? 0 : ressource.id().intValue());
        vue.setNumero(ressource.numero());
        vue.setType(champs.getOrDefault("type", ""));
        vue.setCapacite(ressource.capacite() == null ? 0 : ressource.capacite());
        vue.setPrix(toDouble(champs.get("prix")));
        vue.setStatut(champs.getOrDefault("statut", "Disponible"));
        return vue;
    }

    public static SalleVue toSalle(RessourceResponse ressource) {
        Map<String, String> champs = decode(ressource.description());
        SalleVue vue = new SalleVue();
        vue.setId(ressource.id() == null ? 0 : ressource.id().intValue());
        vue.setNom(ressource.nom());
        vue.setCapacite(ressource.capacite() == null ? 0 : ressource.capacite());
        vue.setPrix(toDouble(champs.get("prix")));
        vue.setEquipements(champs.getOrDefault("equipements", ""));
        vue.setStatut(champs.getOrDefault("statut", "Disponible"));
        return vue;
    }

    public static RessourceRequest toRequest(ChambreVue chambre) {
        String description = "type=" + chambre.getType()
                + "|prix=" + chambre.getPrix()
                + "|statut=" + chambre.getStatut();
        return new RessourceRequest(
                RessourceService.TYPE_CHAMBRE,
                etageFromNumero(chambre.getNumero()),
                chambre.getCapacite(),
                description,
                null,
                chambre.getNumero()
        );
    }

    public static RessourceRequest toRequest(SalleVue salle) {
        String description = "equipements=" + salle.getEquipements()
                + "|prix=" + salle.getPrix()
                + "|statut=" + salle.getStatut();
        return new RessourceRequest(
                RessourceService.TYPE_SALLE,
                0,
                salle.getCapacite(),
                description,
                salle.getNom(),
                null
        );
    }

    private static Integer etageFromNumero(String numero) {
        if (numero != null && !numero.isEmpty() && Character.isDigit(numero.charAt(0))) {
            return Character.getNumericValue(numero.charAt(0));
        }
        return 0;
    }

    private static Map<String, String> decode(String description) {
        Map<String, String> champs = new HashMap<>();
        if (description == null || description.isBlank()) {
            return champs;
        }
        for (String partie : description.split(SEPARATOR)) {
            int index = partie.indexOf('=');
            if (index > 0) {
                champs.put(partie.substring(0, index).trim(), partie.substring(index + 1).trim());
            }
        }
        return champs;
    }

    private static double toDouble(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(valeur);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
