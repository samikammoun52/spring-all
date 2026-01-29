package com.app.repository;

import com.app.model.entity.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    
    List<Inscription> findByEtudiantId(Long etudiantId);
    
    List<Inscription> findByCoursId(Long coursId);
    
    Optional<Inscription> findByEtudiantIdAndCoursId(Long etudiantId, Long coursId);
    
    boolean existsByEtudiantIdAndCoursId(Long etudiantId, Long coursId);
    
    int countByCoursId(Long coursId);
    
    @Query("SELECT i FROM Inscription i WHERE i.etudiant.id = :etudiantId ORDER BY i.dateInscription DESC")
    List<Inscription> findInscriptionsByEtudiantOrderByDate(Long etudiantId);
    
    @Query("SELECT DISTINCT i FROM Inscription i JOIN FETCH i.etudiant JOIN FETCH i.cours WHERE i.cours.id = :coursId ORDER BY i.dateInscription DESC")
    List<Inscription> findInscriptionsByCoursOrderByDate(Long coursId);
    
    @Query("SELECT COUNT(i) FROM Inscription i WHERE i.etudiant.id = :etudiantId")
    int countByEtudiantId(Long etudiantId);
}