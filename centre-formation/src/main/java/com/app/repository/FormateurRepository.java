package com.app.repository;

import com.app.model.entity.Formateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
    
@Repository
public interface FormateurRepository extends JpaRepository<Formateur, Long> {
    
    Optional<Formateur> findByEmail(String email);
        
    boolean existsByEmail(String email);
    
    List<Formateur> findByNomContainingIgnoreCase(String nom);
    
    List<Formateur> findBySpecialiteContainingIgnoreCase(String specialite);
    
    @Query("SELECT f FROM Formateur f LEFT JOIN FETCH f.cours WHERE f.id = :id")
    Optional<Formateur> findByIdWithCours(@Param("id") Long id);
}