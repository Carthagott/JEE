package org.example.api.web;

import org.example.api.model.ChambreVue;
import org.example.api.model.SalleVue;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@Controller
public class PageController {

    // Données fictives conservées en mémoire
    private final List<ChambreVue> chambres = new ArrayList<>(List.of(
            new ChambreVue(1, "101", "Simple", 1, 75.0, "Disponible"),
            new ChambreVue(2, "102", "Double", 2, 95.0, "Occupée"),
            new ChambreVue(3, "103", "Double", 2, 105.0, "Disponible"),
            new ChambreVue(4, "201", "Suite", 4, 180.0, "En maintenance"),
            new ChambreVue(5, "202", "Familiale", 4, 150.0, "Disponible")
    ));

    private final List<SalleVue> salles = new ArrayList<>(List.of(
            new SalleVue(1, "Salle Horizon", 20, 120.0,
                    "Vidéoprojecteur, Wi-Fi", "Disponible"),
            new SalleVue(2, "Salle Atlantique", 50, 250.0,
                    "Écran, Sonorisation, Wi-Fi", "Réservée"),
            new SalleVue(3, "Salle Dune", 12, 90.0,
                    "Écran, Wi-Fi", "Disponible"),
            new SalleVue(4, "Salle Opale", 100, 450.0,
                    "Vidéoprojecteur, Sonorisation, Wi-Fi",
                    "En maintenance")
    ));

    // --------------------------------------------------
    // ACCUEIL
    // --------------------------------------------------

    @GetMapping("/")
    public String accueil() {
        return "dashboard/index";
    }

    // --------------------------------------------------
    // CHAMBRES
    // --------------------------------------------------

    @GetMapping("/chambres")
    public String listeChambres(Model model) {
        model.addAttribute("chambres", chambres);
        return "chambres/liste";
    }

    // Ouvrir le formulaire d'ajout
    @GetMapping("/chambres/nouvelle")
    public String nouvelleChambre(Model model) {
        model.addAttribute("chambre", new ChambreVue());
        return "chambres/formulaire";
    }

    // Ouvrir le formulaire de modification
    @GetMapping("/chambres/{id}/modifier")
    public String modifierChambre(@PathVariable int id, Model model) {

        ChambreVue chambre = chambres.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("chambre", chambre);

        return "chambres/formulaire";
    }

    // Enregistrer une nouvelle chambre ou une modification
    @PostMapping("/chambres/enregistrer")
    public String enregistrerChambre(
            @ModelAttribute("chambre") ChambreVue chambre) {

        if (chambre.getId() == 0) {

            int nouvelId = chambres.stream()
                    .mapToInt(ChambreVue::getId)
                    .max()
                    .orElse(0) + 1;

            chambre.setId(nouvelId);
            chambres.add(chambre);

        } else {

            int index = trouverIndexChambre(chambre.getId());
            chambres.set(index, chambre);
        }

        return "redirect:/chambres";
    }

    private int trouverIndexChambre(int id) {
        for (int i = 0; i < chambres.size(); i++) {
            if (chambres.get(i).getId() == id) {
                return i;
            }
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    // Supprimer une chambre
    @PostMapping("/chambres/{id}/supprimer")
    public String supprimerChambre(@PathVariable int id) {

        boolean supprimee = chambres.removeIf(
                chambre -> chambre.getId() == id
        );

        if (!supprimee) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return "redirect:/chambres";
    }

    // --------------------------------------------------
    // SALLES
    // --------------------------------------------------

    @GetMapping("/salles")
    public String listeSalles(Model model) {
        model.addAttribute("salles", salles);
        return "salles/liste";
    }

    // Ouvrir le formulaire d'ajout
    @GetMapping("/salles/nouvelle")
    public String nouvelleSalle(Model model) {
        model.addAttribute("salle", new SalleVue());
        return "salles/formulaire";
    }

    // Ouvrir le formulaire de modification
    @GetMapping("/salles/{id}/modifier")
    public String modifierSalle(@PathVariable int id, Model model) {

        SalleVue salle = salles.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("salle", salle);

        return "salles/formulaire";
    }

    // Enregistrer une nouvelle salle ou une modification
    @PostMapping("/salles/enregistrer")
    public String enregistrerSalle(
            @ModelAttribute("salle") SalleVue salle) {

        if (salle.getId() == 0) {

            int nouvelId = salles.stream()
                    .mapToInt(SalleVue::getId)
                    .max()
                    .orElse(0) + 1;

            salle.setId(nouvelId);
            salles.add(salle);

        } else {

            int index = trouverIndexSalle(salle.getId());
            salles.set(index, salle);
        }

        return "redirect:/salles";
    }

    private int trouverIndexSalle(int id) {
        for (int i = 0; i < salles.size(); i++) {
            if (salles.get(i).getId() == id) {
                return i;
            }
        }

        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    // Supprimer une salle
    @PostMapping("/salles/{id}/supprimer")
    public String supprimerSalle(@PathVariable int id) {

        boolean supprimee = salles.removeIf(
                salle -> salle.getId() == id
        );

        if (!supprimee) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return "redirect:/salles";
    }
}
