package com.app.service;
 
import com.app.model.entity.Inscription;

import java.util.List;

public interface InscriptionService {
    
    Inscription inscrireEtudiant(Long etudiantId, Long coursId);
    
    void desinscrireEtudiant(Long etudiantId, Long coursId);
    
    void desinscrireById(Long inscriptionId);
    
    List<Inscription> getInscriptionsByEtudiant(Long etudiantId);
    
    List<Inscription> getInscriptionsByCours(Long coursId);
    
    boolean estInscrit(Long etudiantId, Long coursId);
    
    int getNombreInscriptionsByCours(Long coursId);
    
    int getNombreInscriptionsByEtudiant(Long etudiantId);
    
    List<Inscription> getAllInscriptions();
    
    Inscription getInscriptionById(Long id);
    
    List<Inscription> getInscriptionsRecent();
    
    List<Inscription> rechercherInscriptions(String keyword);
}