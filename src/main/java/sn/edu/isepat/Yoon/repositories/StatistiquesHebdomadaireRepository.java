package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.StatistiquesHebdomadaire;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StatistiquesHebdomadaireRepository extends JpaRepository<StatistiquesHebdomadaire, Long> {

    Optional<StatistiquesHebdomadaire> findByAnneeAndNumeroSemaine(Integer annee, Integer numeroSemaine);

    List<StatistiquesHebdomadaire> findByDateDebutSemaineBetweenOrderByDateDebutSemaineDesc(
            LocalDate dateDebut,
            LocalDate dateFin
    );

    boolean existsByAnneeAndNumeroSemaine(Integer annee, Integer numeroSemaine);

    List<StatistiquesHebdomadaire> findTop10ByOrderByDateDebutSemaineDesc();
}
