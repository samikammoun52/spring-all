package com.app.service.implementation;

import com.app.model.dto.EtudiantDTO;
import com.app.model.entity.Etudiant;
import com.app.model.enumeration.Role;
import com.app.repository.EtudiantRepository;
import com.app.service.EtudiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EtudiantServiceImpl implements EtudiantService {
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public Etudiant createEtudiant(EtudiantDTO etudiantDTO) {
        // Vérifier si le matricule existe déjà
        if (etudiantRepository.existsByMatricule(etudiantDTO.getMatricule())) {
            throw new RuntimeException("Matricule déjà utilisé: " + etudiantDTO.getMatricule());
        }
        
        // Vérifier si l'email existe déjà
        if (etudiantRepository.existsByEmail(etudiantDTO.getEmail())) {
            throw new RuntimeException("Email déjà utilisé: " + etudiantDTO.getEmail());
        }
        
        // Créer l'étudiant
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule(etudiantDTO.getMatricule());
        etudiant.setNom(etudiantDTO.getNom());
        etudiant.setPrenom(etudiantDTO.getPrenom());
        etudiant.setEmail(etudiantDTO.getEmail());
        etudiant.setDateInscription(etudiantDTO.getDateInscription());
        etudiant.setRole(Role.ETUDIANT);
        
        // Encoder le mot de passe
        String encodedPassword = passwordEncoder.encode(etudiantDTO.getMotDePasse());
        etudiant.setMotDePasse(encodedPassword);
        
        return etudiantRepository.save(etudiant);
    }
    
    @Override
    public Etudiant updateEtudiant(Long id, EtudiantDTO etudiantDTO) {
        Etudiant etudiant = getEtudiantById(id);
        
        // Vérifier si le nouveau matricule n'est pas déjà utilisé par un autre étudiant
        if (!etudiant.getMatricule().equals(etudiantDTO.getMatricule()) &&
            etudiantRepository.existsByMatricule(etudiantDTO.getMatricule())) {
            throw new RuntimeException("Matricule déjà utilisé: " + etudiantDTO.getMatricule());
        }
        
        // Vérifier si le nouvel email n'est pas déjà utilisé par un autre étudiant
        if (!etudiant.getEmail().equals(etudiantDTO.getEmail()) &&
            etudiantRepository.existsByEmail(etudiantDTO.getEmail())) {
            throw new RuntimeException("Email déjà utilisé: " + etudiantDTO.getEmail());
        }
        
        // Mettre à jour les informations
        etudiant.setMatricule(etudiantDTO.getMatricule());
        etudiant.setNom(etudiantDTO.getNom());
        etudiant.setPrenom(etudiantDTO.getPrenom());
        etudiant.setEmail(etudiantDTO.getEmail());
        
        // Mettre à jour le mot de passe seulement s'il est fourni
        if (etudiantDTO.getMotDePasse() != null && !etudiantDTO.getMotDePasse().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(etudiantDTO.getMotDePasse());
            etudiant.setMotDePasse(encodedPassword);
        }
        
        return etudiantRepository.save(etudiant);
    }
    
    @Override
    public void deleteEtudiant(Long id) {
        if (!etudiantRepository.existsById(id)) {
            throw new RuntimeException("Étudiant non trouvé avec l'ID: " + id);
        }
        etudiantRepository.deleteById(id);
    }
    
    @Override
    public Etudiant getEtudiantById(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'ID: " + id));
    }
    
    @Override
    public List<Etudiant> getAllEtudiants() {
        return etudiantRepository.findAllOrderByNom();
    }
    
    @Override
    public Etudiant getEtudiantByMatricule(String matricule) {
        return etudiantRepository.findByMatricule(matricule)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec le matricule: " + matricule));
    }
    
    @Override
    public Etudiant getEtudiantByEmail(String email) {
        return etudiantRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'email: " + email));
    }
    
    @Override
    public List<Etudiant> searchEtudiants(String keyword) {
        List<Etudiant> byNom = etudiantRepository.findByNomContainingIgnoreCase(keyword);
        List<Etudiant> byPrenom = etudiantRepository.findByPrenomContainingIgnoreCase(keyword);
        
        // Fusionner les résultats sans doublons
        byNom.addAll(byPrenom.stream()
                .filter(etudiant -> !byNom.contains(etudiant))
                .toList());
        
        return byNom;
    }
    
    @Override
    public double calculerMoyenneGenerale(Long etudiantId) {
        Etudiant etudiant = getEtudiantById(etudiantId);
        
        if (etudiant.getNotes().isEmpty()) {
            return 0.0;
        }
        
        double somme = etudiant.getNotes().stream()
                .mapToDouble(note -> note.getValeur())
                .sum();
        
        return somme / etudiant.getNotes().size();
    }
    
    @Override
    public long countEtudiants() {
        return etudiantRepository.count();
    }
}