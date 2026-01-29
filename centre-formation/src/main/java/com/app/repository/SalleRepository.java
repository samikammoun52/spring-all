package com.app.repository;

import com.app.model.entity.Salle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalleRepository extends JpaRepository<Salle, Long> {
    
    Optional<Salle> findByNumero(String numero);
    
    List<Salle> findByNomContainingIgnoreCase(String nom);
    
    List<Salle> findByCapaciteGreaterThanEqual(Integer capacite);
    
    List<Salle> findByEstDisponibleTrue();
    
    @Query("SELECT s FROM Salle s WHERE s.capacite >= :capaciteMin AND s.estDisponible = true")
    List<Salle> findSallesDisponiblesByCapacite(Integer capaciteMin);
    
    @Query("SELECT s FROM Salle s WHERE s.id NOT IN " +
           "(SELECT sc.salle.id FROM SeanceCours sc WHERE sc.dateSeance = :date " +
           "AND ((sc.heureDebut < :heureFin AND sc.heureFin > :heureDebut)))")
    List<Salle> findSallesDisponiblesA(LocalDate date, LocalTime heureDebut, LocalTime heureFin);
    
    @Query("SELECT COUNT(s) FROM Salle s WHERE s.estDisponible = true")
    long countSallesDisponibles();
    
    @Query("SELECT s FROM Salle s WHERE s.equipements LIKE %:equipement%")
    List<Salle> findByEquipement(String equipement);
}