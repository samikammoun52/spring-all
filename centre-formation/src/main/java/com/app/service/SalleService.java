package com.app.service;

import com.app.model.dto.SalleDTO;
import com.app.model.entity.Salle;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface SalleService {
    
    Salle createSalle(SalleDTO salleDTO);
    
    Salle updateSalle(Long id, SalleDTO salleDTO);
    
    void deleteSalle(Long id);
    
    Salle getSalleById(Long id);
    
    List<Salle> getAllSalles();
    
    List<Salle> getSallesDisponibles();
    
    List<Salle> getSallesDisponiblesA(LocalDate date, LocalTime heureDebut, LocalTime heureFin);
    
    List<Salle> getSallesByCapacite(Integer capaciteMin);
    
    List<Salle> searchSalles(String keyword);
    
    List<Salle> getSallesByEquipement(String equipement);
    
    long countSallesDisponibles();
    
    void rendreSalleIndisponible(Long id);
    
    void rendreSalleDisponible(Long id);
}