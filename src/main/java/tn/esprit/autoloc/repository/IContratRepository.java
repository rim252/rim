package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // Partie II — Exercice 9.1 : Chiffre d'affaires par agence (contrats valides)
    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO(
                a.idAgence, a.nom, COALESCE(SUM(c.montantTotal), 0)
            )
            FROM Contrat c
            JOIN c.reservation r
            JOIN r.vehicule v
            JOIN v.agence a
            WHERE c.valide = true
            GROUP BY a.idAgence, a.nom
            ORDER BY SUM(c.montantTotal) DESC
            """)
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    // Partie II — Exercice 9.2 : Contrats valides arrivant à échéance (dateFin de la réservation associée)
    @Query("""
            SELECT c FROM Contrat c
            WHERE c.valide = true
              AND c.reservation.dateFin BETWEEN :aujourdhui AND :dateLimite
            ORDER BY c.reservation.dateFin ASC
            """)
    List<Contrat> trouverContratsAEcheanceProche(
            @Param("aujourdhui") LocalDate aujourdhui,
            @Param("dateLimite") LocalDate dateLimite
    );
}