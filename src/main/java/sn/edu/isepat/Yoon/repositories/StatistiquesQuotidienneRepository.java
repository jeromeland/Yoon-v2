

package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.edu.isepat.Yoon.entities.StatistiquesQuotidienne;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StatistiquesQuotidienneRepository extends JpaRepository<StatistiquesQuotidienne, Long> {

    Optional<StatistiquesQuotidienne> findByDateStat(LocalDate dateStat);

    List<StatistiquesQuotidienne> findByDateStatBetweenOrderByDateStatDesc(
            LocalDate dateDebut,
            LocalDate dateFin
    );

    boolean existsByDateStat(LocalDate dateStat);
}


