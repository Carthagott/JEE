package org.example.api.web;

import org.example.api.dto.RessourceRequest;
import org.example.api.dto.RessourceResponse;
import org.example.api.exception.NotFoundException;
import org.example.api.service.RessourceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PageController.class)
class PageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RessourceService ressourceService;

    @BeforeEach
    void setUp() {
        when(ressourceService.findAll()).thenReturn(List.of(
                chambre(1, "101", "Simple", 1, 75.0, "Disponible"),
                chambre(2, "102", "Double", 2, 95.0, "Occupée"),
                chambre(3, "103", "Double", 2, 105.0, "Disponible"),
                chambre(4, "201", "Suite", 4, 180.0, "En maintenance"),
                chambre(5, "202", "Familiale", 4, 150.0, "Disponible"),
                salle(1, "Salle Horizon", 20, "Vidéoprojecteur, Wi-Fi", 120.0, "Disponible"),
                salle(2, "Salle Atlantique", 50, "Écran, Sonorisation, Wi-Fi", 250.0, "Réservée"),
                salle(3, "Salle Dune", 12, "Écran, Wi-Fi", 90.0, "Disponible"),
                salle(4, "Salle Opale", 100, "Vidéoprojecteur, Sonorisation, Wi-Fi", 450.0, "En maintenance")
        ));
    }

    // --------------------------------------------------
    // Pages
    // --------------------------------------------------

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
                .andExpect(content().string(containsString("101")))
                .andExpect(content().string(containsString("Simple")))
                .andExpect(content().string(containsString("75.0")));
    }

    @Test
    void afficherListeSalles() throws Exception {
        mockMvc.perform(get("/salles"))
                .andExpect(status().isOk())
                .andExpect(view().name("salles/liste"))
                .andExpect(content().string(containsString("Salle Horizon")))
                .andExpect(content().string(containsString("Vidéoprojecteur")));
    }

    // --------------------------------------------------
    // Chambres
    // --------------------------------------------------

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

        ArgumentCaptor<RessourceRequest> captor = ArgumentCaptor.forClass(RessourceRequest.class);
        verify(ressourceService).create(captor.capture());

        RessourceRequest request = captor.getValue();
        assertThat(request.type()).isEqualTo(RessourceService.TYPE_CHAMBRE);
        assertThat(request.numero()).isEqualTo("301");
        assertThat(request.etage()).isEqualTo(3);
        assertThat(request.capacite()).isEqualTo(2);
        assertThat(request.description()).contains("type=Double", "prix=110.0", "statut=Disponible");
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
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/chambres"));

        ArgumentCaptor<RessourceRequest> captor = ArgumentCaptor.forClass(RessourceRequest.class);
        verify(ressourceService).update(eq(1L), captor.capture());

        RessourceRequest request = captor.getValue();
        assertThat(request.description()).contains("type=Suite", "prix=200.0");
    }

    @Test
    void supprimerChambre() throws Exception {
        when(ressourceService.findById(1L)).thenReturn(chambre(1, "101", "Simple", 1, 75.0, "Disponible"));

        mockMvc.perform(post("/chambres/1/supprimer"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/chambres"));

        verify(ressourceService).findById(1L);
        verify(ressourceService).delete(1L);
    }

    // --------------------------------------------------
    // Salles
    // --------------------------------------------------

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

        ArgumentCaptor<RessourceRequest> captor = ArgumentCaptor.forClass(RessourceRequest.class);
        verify(ressourceService).create(captor.capture());

        RessourceRequest request = captor.getValue();
        assertThat(request.type()).isEqualTo(RessourceService.TYPE_SALLE);
        assertThat(request.nom()).isEqualTo("Salle Test");
        assertThat(request.etage()).isZero();
        assertThat(request.capacite()).isEqualTo(30);
        assertThat(request.description()).contains("equipements=Wi-Fi, Écran", "prix=150.0", "statut=Disponible");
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
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/salles"));

        ArgumentCaptor<RessourceRequest> captor = ArgumentCaptor.forClass(RessourceRequest.class);
        verify(ressourceService).update(eq(1L), captor.capture());

        RessourceRequest request = captor.getValue();
        assertThat(request.nom()).isEqualTo("Salle Horizon Modifiée");
        assertThat(request.description()).contains("equipements=Wi-Fi", "prix=180.0");
    }

    @Test
    void supprimerSalle() throws Exception {
        when(ressourceService.findById(1L)).thenReturn(salle(1, "Salle Horizon", 20, "Vidéoprojecteur, Wi-Fi", 120.0, "Disponible"));

        mockMvc.perform(post("/salles/1/supprimer"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/salles"));

        verify(ressourceService).findById(1L);
        verify(ressourceService).delete(1L);
    }

    // --------------------------------------------------
    // Erreurs
    // --------------------------------------------------

    @Test
    void modifierSalleInexistante() throws Exception {
        when(ressourceService.findById(999L)).thenThrow(new NotFoundException("Ressource 999 introuvable"));

        mockMvc.perform(get("/salles/999/modifier"))
                .andExpect(status().isNotFound());
    }

    @Test
    void supprimerChambreInexistante() throws Exception {
        when(ressourceService.findById(999L)).thenThrow(new NotFoundException("Ressource 999 introuvable"));

        mockMvc.perform(post("/chambres/999/supprimer"))
                .andExpect(status().isNotFound());
    }

    private static RessourceResponse chambre(long id, String numero, String type,
                                             int capacite, double prix, String statut) {
        return new RessourceResponse(
                id,
                RessourceService.TYPE_CHAMBRE,
                Character.getNumericValue(numero.charAt(0)),
                capacite,
                "type=" + type + "|prix=" + prix + "|statut=" + statut,
                null,
                numero
        );
    }

    private static RessourceResponse salle(long id, String nom, int capacite,
                                           String equipements, double prix, String statut) {
        return new RessourceResponse(
                id,
                RessourceService.TYPE_SALLE,
                0,
                capacite,
                "equipements=" + equipements + "|prix=" + prix + "|statut=" + statut,
                nom,
                null
        );
    }
}
