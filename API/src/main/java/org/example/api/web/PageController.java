package org.example.api.web;

import org.example.api.dto.RessourceRequest;
import org.example.api.dto.RessourceResponse;
import org.example.api.model.ChambreVue;
import org.example.api.model.SalleVue;
import org.example.api.service.RessourceService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PageController {

    private final RessourceService ressourceService;

    public PageController(RessourceService ressourceService) {
        this.ressourceService = ressourceService;
    }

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
        model.addAttribute("chambres", ressourceService.findAll().stream()
                .filter(r -> RessourceService.TYPE_CHAMBRE.equals(r.type()))
                .map(FrontRessourceAdapter::toChambre)
                .toList());
        return "chambres/liste";
    }

    @GetMapping("/chambres/nouvelle")
    public String nouvelleChambre(Model model) {
        model.addAttribute("chambre", new ChambreVue());
        return "chambres/formulaire";
    }

    @GetMapping("/chambres/{id}/modifier")
    public String modifierChambre(@PathVariable int id, Model model) {
        RessourceResponse ressource = ressourceService.findById((long) id);
        if (!RessourceService.TYPE_CHAMBRE.equals(ressource.type())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("chambre", FrontRessourceAdapter.toChambre(ressource));
        return "chambres/formulaire";
    }

    @PostMapping("/chambres/enregistrer")
    public String enregistrerChambre(@ModelAttribute("chambre") ChambreVue chambre) {
        RessourceRequest request = FrontRessourceAdapter.toRequest(chambre);
        if (chambre.getId() == 0) {
            ressourceService.create(request);
        } else {
            ressourceService.update((long) chambre.getId(), request);
        }
        return "redirect:/chambres";
    }

    @PostMapping("/chambres/{id}/supprimer")
    public String supprimerChambre(@PathVariable int id) {
        RessourceResponse ressource = ressourceService.findById((long) id);
        if (!RessourceService.TYPE_CHAMBRE.equals(ressource.type())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        ressourceService.delete((long) id);
        return "redirect:/chambres";
    }

    // --------------------------------------------------
    // SALLES
    // --------------------------------------------------

    @GetMapping("/salles")
    public String listeSalles(Model model) {
        model.addAttribute("salles", ressourceService.findAll().stream()
                .filter(r -> RessourceService.TYPE_SALLE.equals(r.type()))
                .map(FrontRessourceAdapter::toSalle)
                .toList());
        return "salles/liste";
    }

    @GetMapping("/salles/nouvelle")
    public String nouvelleSalle(Model model) {
        model.addAttribute("salle", new SalleVue());
        return "salles/formulaire";
    }

    @GetMapping("/salles/{id}/modifier")
    public String modifierSalle(@PathVariable int id, Model model) {
        RessourceResponse ressource = ressourceService.findById((long) id);
        if (!RessourceService.TYPE_SALLE.equals(ressource.type())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("salle", FrontRessourceAdapter.toSalle(ressource));
        return "salles/formulaire";
    }

    @PostMapping("/salles/enregistrer")
    public String enregistrerSalle(@ModelAttribute("salle") SalleVue salle) {
        RessourceRequest request = FrontRessourceAdapter.toRequest(salle);
        if (salle.getId() == 0) {
            ressourceService.create(request);
        } else {
            ressourceService.update((long) salle.getId(), request);
        }
        return "redirect:/salles";
    }

    @PostMapping("/salles/{id}/supprimer")
    public String supprimerSalle(@PathVariable int id) {
        RessourceResponse ressource = ressourceService.findById((long) id);
        if (!RessourceService.TYPE_SALLE.equals(ressource.type())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        ressourceService.delete((long) id);
        return "redirect:/salles";
    }
}
