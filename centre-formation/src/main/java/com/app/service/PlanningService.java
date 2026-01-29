package com.app.service;


import com.app.model.dto.EmploiDuTempsDTO;
import com.app.model.dto.SeanceCoursDTO;
import com.app.model.entity.SeanceCours;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public interface PlanningService {
    
    SeanceCours planifierSeance(SeanceCoursDTO seanceDTO);
    
    SeanceCours mettreAJourSeance(Long id, SeanceCoursDTO seanceDTO);
    
    void annulerSeance(Long id);
    
    void confirmerSeance(Long id);
    
    SeanceCours getSeanceById(Long id);
    
    List<SeanceCours> getAllSeances();
    
    List<SeanceCours> getSeancesByCours(Long coursId);
    
    List<SeanceCours> getSeancesBySalle(Long salleId);
    
    List<SeanceCours> getSeancesByFormateur(Long formateurId);
    
    List<SeanceCours> getSeancesByEtudiant(Long etudiantId);
    
    List<SeanceCours> getSeancesByDate(LocalDate date);
    
    List<SeanceCours> getSeancesByPeriode(LocalDate debut, LocalDate fin);
    
    List<SeanceCours> getSeancesFutures();
    
    List<SeanceCours> getSeancesEnCours();
    
    EmploiDuTempsDTO getEmploiDuTempsEtudiant(Long etudiantId, LocalDate debut, LocalDate fin);
    
    EmploiDuTempsDTO getEmploiDuTempsFormateur(Long formateurId, LocalDate debut, LocalDate fin);
    
    List<SeanceCours> verifierConflits(SeanceCoursDTO seanceDTO);
    
    boolean salleEstDisponible(Long salleId, LocalDate date, LocalTime debut, LocalTime fin);
    
    boolean formateurEstDisponible(Long formateurId, LocalDate date, LocalTime debut, LocalTime fin);
    
    boolean etudiantEstDisponible(Long etudiantId, LocalDate date, LocalTime debut, LocalTime fin);
    
    Map<String, Object> getStatistiquesPlanning(LocalDate debut, LocalDate fin);
    
    List<SeanceCours> getSeancesNonConfirmees();
    
    long countSeances();
}