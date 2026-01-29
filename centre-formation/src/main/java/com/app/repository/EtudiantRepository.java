package com.app.repository;

import com.app.model.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.query.Param;

@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    
    Optional<Etudiant> findByMatricule(String matricule);
    
    Optional<Etudiant> findByEmail(String email);
    
    List<Etudiant> findByNomContainingIgnoreCase(String nom);
    
    List<Etudiant> findByPrenomContainingIgnoreCase(String prenom);
    
    @Query("SELECT e FROM Etudiant e LEFT JOIN FETCH e.inscriptions WHERE e.id = :id")
    Optional<Etudiant> findByIdWithInscriptions(@Param("id") Long id);
    
    boolean existsByMatricule(String matricule);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT e FROM Etudiant e ORDER BY e.nom, e.prenom")
    List<Etudiant> findAllOrderByNom();
}