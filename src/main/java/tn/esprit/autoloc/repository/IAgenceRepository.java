package tn.esprit.autoloc.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // Partie I — Exercice 5 : Query Methods
    Optional<Agence> findByVille(String ville);

    Optional<Agence> findFirstByVille(String ville);

    Optional<Agence> findByNomContaining(String nom);

    Optional<Agence> findFirstByNomContaining(String nom);
}