package com.app.repository;

import com.app.model.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CoursRepository extends JpaRepository<Cours, Long> {
    
    Optional<Cours> findByCode(String code);
    
    List<Cours> findByTitreContainingIgnoreCase(String titre);
    
    List<Cours> findByFormateurId(Long formateurId);
    
    @Query("SELECT c FROM Cours c WHERE c.formateur IS NULL")
    List<Cours> findCoursWithoutFormateur();
    
 // Ajouter ces méthodes dans l'interface CoursRepository
    @Query("SELECT c FROM Cours c WHERE c.estOuvertInscription = true AND c.placesDisponibles > 0")
    List<Cours> findCoursOuvertsInscription();

    @Query("SELECT c FROM Cours c WHERE c.estOuvertInscription = true AND c.placesDisponibles > 0 AND c.formateur IS NOT NULL")
    List<Cours> findCoursOuvertsAvecFormateur();

    @Query("SELECT c FROM Cours c WHERE c.dateDebut <= CURRENT_DATE AND c.dateFin >= CURRENT_DATE")
    List<Cours> findCoursEnCours();

    @Query("SELECT c FROM Cours c WHERE c.placesDisponibles <= 5")
    List<Cours> findCoursPresqueComplets();

}
