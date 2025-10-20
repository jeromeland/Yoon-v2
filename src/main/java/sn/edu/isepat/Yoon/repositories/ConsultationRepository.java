package sn.edu.isepat.Yoon.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.edu.isepat.Yoon.entities.Consultation;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
}