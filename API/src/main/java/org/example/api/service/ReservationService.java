package org.example.api.service;

import org.example.api.dto.ReservationRequest;
import org.example.api.dto.ReservationResponse;
import org.example.api.entity.Reservation;
import org.example.api.entity.Ressource;
import org.example.api.entity.StatutReservation;
import org.example.api.exception.BadRequestException;
import org.example.api.exception.ConflictException;
import org.example.api.exception.NotFoundException;
import org.example.api.mapper.ReservationMapper;
import org.example.api.repository.ReservationRepository;
import org.example.api.repository.RessourceRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private static final long AUCUNE_RESERVATION = -1L;

    private final ReservationRepository reservationRepository;
    private final RessourceRepository ressourceRepository;
    private final ReservationMapper reservationMapper;

    public ReservationService(ReservationRepository reservationRepository,
                              RessourceRepository ressourceRepository,
                              ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.ressourceRepository = ressourceRepository;
        this.reservationMapper = reservationMapper;
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> findAll(StatutReservation statut) {
        Sort sort = Sort.by(Sort.Direction.DESC, "dateDebut");
        List<Reservation> reservations = statut == null
                ? reservationRepository.findAll(sort)
                : reservationRepository.findByStatut(statut, sort);
        return reservations.stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        return reservationMapper.toResponse(getEntity(id));
    }

    @Transactional
    public ReservationResponse create(ReservationRequest request) {
        validatePeriode(request.dateDebut(), request.dateFin());

        Reservation reservation = new Reservation();
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setPrixSejour(request.prixSejour());
        reservation.setStatut(request.statut() == null ? StatutReservation.EN_ATTENTE : request.statut());
        reservation.setRessources(loadRessources(request.ressourceIds()));

        verifierConflitDePeriode(reservation, AUCUNE_RESERVATION);

        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse update(Long id, ReservationRequest request) {
        Reservation reservation = getEntity(id);
        validatePeriode(request.dateDebut(), request.dateFin());

        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setPrixSejour(request.prixSejour());
        if (request.statut() != null) {
            reservation.setStatut(request.statut());
        }
        reservation.setRessources(loadRessources(request.ressourceIds()));

        verifierConflitDePeriode(reservation, id);

        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse updateStatut(Long id, StatutReservation statut) {
        Reservation reservation = getEntity(id);
        if (reservation.getStatut() == StatutReservation.TERMINEE) {
            throw new ConflictException("Une réservation terminée ne peut plus changer de statut");
        }
        reservation.setStatut(statut);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public void delete(Long id) {
        reservationRepository.delete(getEntity(id));
    }

    private Reservation getEntity(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation " + id + " introuvable"));
    }

    private void validatePeriode(java.time.LocalDate dateDebut, java.time.LocalDate dateFin) {
        if (!dateFin.isAfter(dateDebut)) {
            throw new BadRequestException("La date de fin doit être strictement postérieure à la date de début");
        }
    }

    private Set<Ressource> loadRessources(List<Long> ids) {
        List<Long> uniques = ids.stream().distinct().toList();
        Set<Ressource> ressources = new LinkedHashSet<>(ressourceRepository.findAllById(uniques));

        List<Long> manquantes = uniques.stream()
                .filter(id -> ressources.stream().noneMatch(r -> id.equals(r.getId())))
                .toList();
        if (!manquantes.isEmpty()) {
            throw new NotFoundException("Ressource(s) introuvable(s) : " + manquantes);
        }
        return ressources;
    }

    private void verifierConflitDePeriode(Reservation reservation, Long excludeId) {
        Set<Long> idsRessources = reservation.getRessources().stream()
                .map(Ressource::getId)
                .collect(Collectors.toSet());

        Set<Long> conflits = reservationRepository.findReservationsEnConflit(
                idsRessources,
                reservation.getDateDebut(),
                reservation.getDateFin(),
                StatutReservation.ANNULEE,
                excludeId == null ? AUCUNE_RESERVATION : excludeId
        );

        if (!conflits.isEmpty()) {
            throw new ConflictException(
                    "Ressource(s) déjà réservée(s) sur cette période, réservation(s) en conflit : "
                            + conflits.stream().sorted().toList());
        }
    }
}
