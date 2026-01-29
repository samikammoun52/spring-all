package com.app.repository;


import com.app.model.entity.SeanceCours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface SeanceCoursRepository extends JpaRepository<SeanceCours, Long> {
    
    List<SeanceCours> findByCoursId(Long coursId);
    
    List<SeanceCours> findBySalleId(Long salleId);
    
    List<SeanceCours> findByDateSeance(LocalDate date);
    
    List<SeanceCours> findByDateSeanceBetween(LocalDate dateDebut, LocalDate dateFin);
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.cours.formateur.id = :formateurId")
    List<SeanceCours> findByFormateurId(Long formateurId);
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.cours.id IN " +
           "(SELECT i.cours.id FROM Inscription i WHERE i.etudiant.id = :etudiantId)")
    List<SeanceCours> findByEtudiantId(Long etudiantId);
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.salle.id = :salleId " +
           "AND sc.dateSeance = :date " +
           "AND ((sc.heureDebut < :heureFin AND sc.heureFin > :heureDebut))")
    List<SeanceCours> findConflitsSalle(Long salleId, LocalDate date, 
                                       LocalTime heureDebut, LocalTime heureFin);
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.cours.formateur.id = :formateurId " +
           "AND sc.dateSeance = :date " +
           "AND ((sc.heureDebut < :heureFin AND sc.heureFin > :heureDebut))")
    List<SeanceCours> findConflitsFormateur(Long formateurId, LocalDate date,
                                           LocalTime heureDebut, LocalTime heureFin);
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.cours.id IN " +
           "(SELECT i.cours.id FROM Inscription i WHERE i.etudiant.id = :etudiantId) " +
           "AND sc.dateSeance = :date " +
           "AND ((sc.heureDebut < :heureFin AND sc.heureFin > :heureDebut))")
    List<SeanceCours> findConflitsEtudiant(Long etudiantId, LocalDate date,
                                          LocalTime heureDebut, LocalTime heureFin);
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.dateSeance >= CURRENT_DATE " +
           "ORDER BY sc.dateSeance, sc.heureDebut")
    List<SeanceCours> findSeancesFutures();
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.dateSeance = CURRENT_DATE " +
           "AND sc.heureDebut <= CURRENT_TIME AND sc.heureFin >= CURRENT_TIME")
    List<SeanceCours> findSeancesEnCours();
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.estConfirme = false " +
           "AND sc.dateSeance >= CURRENT_DATE")
    List<SeanceCours> findSeancesNonConfirmees();
    
    @Query("SELECT sc FROM SeanceCours sc WHERE sc.dateSeance BETWEEN :debut AND :fin " +
           "ORDER BY sc.dateSeance, sc.heureDebut")
    List<SeanceCours> findSeancesParPeriode(LocalDate debut, LocalDate fin);
    
    @Query("SELECT DISTINCT sc.dateSeance FROM SeanceCours sc " +
           "WHERE sc.dateSeance BETWEEN :debut AND :fin " +
           "ORDER BY sc.dateSeance")
    List<LocalDate> findDatesOccupees(LocalDate debut, LocalDate fin);
    
    @Query("SELECT sc.salle, COUNT(sc) as nbSeances FROM SeanceCours sc " +
           "WHERE sc.dateSeance BETWEEN :debut AND :fin " +
           "GROUP BY sc.salle ORDER BY nbSeances DESC")
    List<Object[]> findSallesOccupees(LocalDate debut, LocalDate fin);
}