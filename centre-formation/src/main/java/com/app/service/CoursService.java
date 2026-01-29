package com.app.service;

import com.app.model.dto.CoursDTO;
import com.app.model.entity.Cours;

import java.util.List;

public interface CoursService {
    
    Cours createCours(CoursDTO coursDTO);
    
    Cours updateCours(Long id, CoursDTO coursDTO);
    
    void deleteCours(Long id);
    
    Cours getCoursById(Long id);
    
    List<Cours> getAllCours();
    
    List<Cours> getCoursOuvertsInscription();
    
    List<Cours> getCoursAvecFormateur();
    
    List<Cours> getCoursSansFormateur();
    
    List<Cours> getCoursEnCours();
    
    List<Cours> getCoursPresqueComplets();
    
    Cours getCoursByCode(String code);
    
    List<Cours> searchCours(String keyword);
    
    List<Cours> getCoursByFormateur(Long formateurId);
    
    long countCours();
    
    void ouvrirInscriptions(Long coursId);
    
    void fermerInscriptions(Long coursId);
    
    void modifierPlacesDisponibles(Long coursId, Integer nouvellesPlaces);
}