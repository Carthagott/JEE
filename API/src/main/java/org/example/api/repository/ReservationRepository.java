package org.example.api.repository;

import org.example.api.entity.Reservation;
import org.example.api.entity.StatutReservation;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByStatut(StatutReservation statut, Sort sort);

    @Query("""
            select r.id from Reservation r
            join r.ressources res
            where res.id in (:ressourceIds)
              and r.statut <> :statutExclu
              and r.dateDebut < :nouveauFin
              and r.dateFin > :nouveauDebut
              and r.id <> :excludeId
            """)
    Set<Long> findReservationsEnConflit(@Param("ressourceIds") Collection<Long> ressourceIds,
                                        @Param("nouveauDebut") LocalDate nouveauDebut,
                                        @Param("nouveauFin") LocalDate nouveauFin,
                                        @Param("statutExclu") StatutReservation statutExclu,
                                        @Param("excludeId") Long excludeId);
}
