package com.app.service;

import com.app.model.dto.FormateurDTO;
import com.app.model.entity.Formateur;

import java.util.List;

public interface FormateurService {
    
    Formateur createFormateur(FormateurDTO formateurDTO);
    
    Formateur updateFormateur(Long id, FormateurDTO formateurDTO);
    
    Formateur getFormateurByIdWithCours(Long id);
    
    Formateur getFormateurById(Long id);
    
    List<Formateur> getAllFormateurs();
    
    Formateur getFormateurByEmail(String email);
    
    List<Formateur> searchFormateurs(String keyword);
    
    List<Formateur> findBySpecialite(String specialite);
    
    long countFormateurs();
    
    boolean existsByEmail(String email);
    
    void deleteFormateur(Long id);
}