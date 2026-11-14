package org.example.api.service;

import org.example.api.dto.RessourceRequest;
import org.example.api.dto.RessourceResponse;
import org.example.api.entity.Chambre;
import org.example.api.entity.Ressource;
import org.example.api.entity.Salle;
import org.example.api.exception.BadRequestException;
import org.example.api.exception.NotFoundException;
import org.example.api.mapper.RessourceMapper;
import org.example.api.repository.RessourceRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RessourceService {

    public static final String TYPE_SALLE = "SALLE";
    public static final String TYPE_CHAMBRE = "CHAMBRE";

    private final RessourceRepository ressourceRepository;
    private final RessourceMapper ressourceMapper;

    public RessourceService(RessourceRepository ressourceRepository, RessourceMapper ressourceMapper) {
        this.ressourceRepository = ressourceRepository;
        this.ressourceMapper = ressourceMapper;
    }

    @Transactional(readOnly = true)
    public List<RessourceResponse> findAll() {
        return ressourceRepository.findAll(Sort.by("id")).stream()
                .map(ressourceMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RessourceResponse findById(Long id) {
        return ressourceMapper.toResponse(getEntity(id));
    }

    @Transactional
    public RessourceResponse create(RessourceRequest request) {
        validate(request, null);
        Ressource ressource = switch (request.type()) {
            case TYPE_SALLE -> {
                Salle salle = new Salle();
                salle.setNom(request.nom());
                yield salle;
            }
            case TYPE_CHAMBRE -> {
                Chambre chambre = new Chambre();
                chambre.setNumero(request.numero());
                yield chambre;
            }
            default -> throw new BadRequestException(
                    "Type de ressource invalide : " + request.type() + " (attendu SALLE ou CHAMBRE)");
        };
        ressource.setEtage(request.etage());
        ressource.setCapacite(request.capacite());
        ressource.setDescription(request.description());
        return ressourceMapper.toResponse(ressourceRepository.save(ressource));
    }

    @Transactional
    public RessourceResponse update(Long id, RessourceRequest request) {
        Ressource ressource = getEntity(id);
        validate(request, id);

        if (ressource instanceof Salle salle) {
            if (!TYPE_SALLE.equals(request.type())) {
                throw new BadRequestException("Impossible de convertir une SALLE en " + request.type());
            }
            salle.setNom(request.nom());
        } else if (ressource instanceof Chambre chambre) {
            if (!TYPE_CHAMBRE.equals(request.type())) {
                throw new BadRequestException("Impossible de convertir une CHAMBRE en " + request.type());
            }
            chambre.setNumero(request.numero());
        }

        ressource.setEtage(request.etage());
        ressource.setCapacite(request.capacite());
        ressource.setDescription(request.description());
        return ressourceMapper.toResponse(ressourceRepository.save(ressource));
    }

    @Transactional
    public void delete(Long id) {
        Ressource ressource = getEntity(id);
        if (!ressource.getReservations().isEmpty()) {
            throw new BadRequestException(
                    "Suppression impossible : la ressource " + id + " est liée à "
                            + ressource.getReservations().size() + " réservation(s)");
        }
        ressourceRepository.delete(ressource);
    }

    private Ressource getEntity(Long id) {
        return ressourceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ressource " + id + " introuvable"));
    }

    private void validate(RessourceRequest request, Long id) {
        if (!TYPE_SALLE.equals(request.type()) && !TYPE_CHAMBRE.equals(request.type())) {
            throw new BadRequestException(
                    "Type de ressource invalide : " + request.type() + " (attendu SALLE ou CHAMBRE)");
        }
        if (request.capacite() == null || request.capacite() <= 0) {
            throw new BadRequestException("La capacité doit être strictement positive");
        }
        if (request.etage() == null) {
            throw new BadRequestException("L'étage est obligatoire");
        }
        if (TYPE_SALLE.equals(request.type())) {
            if (request.nom() == null || request.nom().isBlank()) {
                throw new BadRequestException("Le nom est obligatoire pour une SALLE");
            }
            if (request.numero() != null) {
                throw new BadRequestException("Le champ numéro n'est pas applicable à une SALLE");
            }
        } else {
            if (request.numero() == null || request.numero().isBlank()) {
                throw new BadRequestException("Le numéro est obligatoire pour une CHAMBRE");
            }
            if (request.nom() != null) {
                throw new BadRequestException("Le champ nom n'est pas applicable à une CHAMBRE");
            }
        }
    }
}
