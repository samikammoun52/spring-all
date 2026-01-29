package com.app.service;

import com.app.model.dto.EtudiantDTO;
import com.app.model.entity.Etudiant;

import java.util.List;

public interface EtudiantService {
    
    Etudiant createEtudiant(EtudiantDTO etudiantDTO);
    
    Etudiant updateEtudiant(Long id, EtudiantDTO etudiantDTO);
    
    void deleteEtudiant(Long id);
    
    Etudiant getEtudiantById(Long id);
    
    List<Etudiant> getAllEtudiants();
    
    Etudiant getEtudiantByMatricule(String matricule);
    
    Etudiant getEtudiantByEmail(String email);
    
    List<Etudiant> searchEtudiants(String keyword);
    
    double calculerMoyenneGenerale(Long etudiantId);
    
    long countEtudiants();
}
