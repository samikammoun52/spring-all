package com.app.service.implementation;


import com.app.model.dto.FormateurDTO;
import com.app.model.entity.Formateur;
import com.app.model.enumeration.Role;
import com.app.repository.FormateurRepository;
import com.app.service.FormateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class FormateurServiceImpl implements FormateurService {
    
    @Autowired
    private FormateurRepository formateurRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public Formateur createFormateur(FormateurDTO formateurDTO) {
        // Vérifier si l'email existe déjà
        if (existsByEmail(formateurDTO.getEmail())) {
            throw new RuntimeException("Email déjà utilisé: " + formateurDTO.getEmail());
        }
        
        // Créer le formateur
        Formateur formateur = new Formateur();
        formateur.setNom(formateurDTO.getNom());
        formateur.setPrenom(formateurDTO.getPrenom());
        formateur.setSpecialite(formateurDTO.getSpecialite());
        formateur.setEmail(formateurDTO.getEmail());
        formateur.setRole(Role.FORMATEUR);
        
        // Encoder le mot de passe
        String encodedPassword = passwordEncoder.encode(formateurDTO.getMotDePasse());
        formateur.setMotDePasse(encodedPassword);
        
        return formateurRepository.save(formateur);
    }
    
    @Override
    public Formateur updateFormateur(Long id, FormateurDTO formateurDTO) {
        Formateur formateur = getFormateurById(id);
        
        // Vérifier si le nouvel email n'est pas déjà utilisé par un autre formateur
        if (!formateur.getEmail().equals(formateurDTO.getEmail()) &&
            existsByEmail(formateurDTO.getEmail())) {
            throw new RuntimeException("Email déjà utilisé: " + formateurDTO.getEmail());
        }
        
        // Mettre à jour les informations
        formateur.setNom(formateurDTO.getNom());
        formateur.setPrenom(formateurDTO.getPrenom());
        formateur.setSpecialite(formateurDTO.getSpecialite());
        formateur.setEmail(formateurDTO.getEmail());
        
        // Mettre à jour le mot de passe seulement s'il est fourni
        if (formateurDTO.getMotDePasse() != null && !formateurDTO.getMotDePasse().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(formateurDTO.getMotDePasse());
            formateur.setMotDePasse(encodedPassword);
        }
        
        return formateurRepository.save(formateur);
    }
    
    @Override
    public void deleteFormateur(Long id) {
        Formateur formateur = getFormateurById(id);
        
        // Vérifier si le formateur a des cours associés
        if (!formateur.getCours().isEmpty()) {
            throw new RuntimeException("Impossible de supprimer ce formateur car il a des cours associés");
        }
        
        formateurRepository.delete(formateur);
    }
    
    @Override
    public Formateur getFormateurById(Long id) {
        return formateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Formateur non trouvé avec l'ID: " + id));
    }
    
    @Override
    public Formateur getFormateurByIdWithCours(Long id) {
        return formateurRepository.findByIdWithCours(id)
                .orElseThrow(() -> new RuntimeException("Formateur non trouvé avec l'ID: " + id));
    }
    
    @Override
    public List<Formateur> getAllFormateurs() {
        return formateurRepository.findAll();
    }
    
    @Override
    public Formateur getFormateurByEmail(String email) {
        return formateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Formateur non trouvé avec l'email: " + email));
    }
    
    @Override
    public List<Formateur> searchFormateurs(String keyword) {
        List<Formateur> result = new ArrayList<>();
        
        // Recherche par nom
        result.addAll(formateurRepository.findByNomContainingIgnoreCase(keyword));
        
        // Recherche par spécialité
        List<Formateur> bySpecialite = formateurRepository.findBySpecialiteContainingIgnoreCase(keyword);
        for (Formateur formateur : bySpecialite) {
            if (!result.contains(formateur)) {
                result.add(formateur);
            }
        }
        
        return result;
    }
    
    @Override
    public List<Formateur> findBySpecialite(String specialite) {
        return formateurRepository.findBySpecialiteContainingIgnoreCase(specialite);
    }
    
    @Override
    public long countFormateurs() {
        return formateurRepository.count();
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return formateurRepository.findByEmail(email).isPresent();
    }
    
    public List<String> getAllSpecialites() {
    	List<String> specialités = formateurRepository.findAll().stream()
                .map(Formateur::getSpecialite)
                .distinct()
                .sorted()
                .toList();
         return specialités;
    }
}