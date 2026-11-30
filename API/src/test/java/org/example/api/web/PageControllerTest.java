package org.example.api.web;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@WebMvcTest(PageController.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Test des pages
    @Test
    void afficherDashboard() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"));
    }

    @Test
    void afficherListeChambres() throws Exception {
        mockMvc.perform(get("/chambres"))
                .andExpect(status().isOk())
                .andExpect(view().name("chambres/liste"))
                .andExpect(content().string(
                        containsString("101")
                ));
    }

    @Test
    void afficherListeSalles() throws Exception {
        mockMvc.perform(get("/salles"))
                .andExpect(status().isOk())
                .andExpect(view().name("salles/liste"))
                .andExpect(content().string(
                        containsString("Salle Horizon")
                ));
    }


    // Test des chambres
    @Test
    void ajouterChambre() throws Exception {

        mockMvc.perform(post("/chambres/enregistrer")
                        .param("id", "0")
                        .param("numero", "301")
                        .param("type", "Double")
                        .param("capacite", "2")
                        .param("prix", "110.0")
                        .param("statut", "Disponible"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/chambres"));

        mockMvc.perform(get("/chambres"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("301")
                ));
    }

    @Test
    void modifierChambre() throws Exception {

        mockMvc.perform(post("/chambres/enregistrer")
                        .param("id", "1")
                        .param("numero", "101")
                        .param("type", "Suite")
                        .param("capacite", "4")
                        .param("prix", "200.0")
                        .param("statut", "Disponible"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/chambres"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("200.0")
                ));
    }

    @Test
    void supprimerChambre() throws Exception {

        mockMvc.perform(post("/chambres/1/supprimer"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/chambres"));

        mockMvc.perform(get("/chambres"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        not(containsString("101"))
                ));
    }

    // Test des salles
    @Test
    void ajouterSalle() throws Exception {

        mockMvc.perform(post("/salles/enregistrer")
                        .param("id", "0")
                        .param("nom", "Salle Test")
                        .param("capacite", "30")
                        .param("prix", "150.0")
                        .param("equipements", "Wi-Fi, Écran")
                        .param("statut", "Disponible"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/salles"));

        mockMvc.perform(get("/salles"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("Salle Test")
                ));
    }

    @Test
    void modifierSalle() throws Exception {

        mockMvc.perform(post("/salles/enregistrer")
                        .param("id", "1")
                        .param("nom", "Salle Horizon Modifiée")
                        .param("capacite", "40")
                        .param("prix", "180.0")
                        .param("equipements", "Wi-Fi")
                        .param("statut", "Disponible"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/salles"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("Salle Horizon Modifiée")
                ));
    }

    @Test
    void supprimerSalle() throws Exception {

        mockMvc.perform(post("/salles/1/supprimer"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/salles"));

        mockMvc.perform(get("/salles"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        not(containsString("Salle Horizon"))
                ));
    }

    // Test des erreurs
    @Test
    void modifierSalleInexistante() throws Exception {
        mockMvc.perform(get("/salles/999/modifier"))
                .andExpect(status().isNotFound());
    }

    @Test
    void supprimerChambreInexistante() throws Exception {
        mockMvc.perform(post("/chambres/999/supprimer"))
                .andExpect(status().isNotFound());
    }
}

