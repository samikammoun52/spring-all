package com.app.service.implementation;

import com.app.model.entity.Cours;
import com.app.model.entity.Etudiant;
import com.app.model.entity.Inscription;
import com.app.repository.CoursRepository;
import com.app.repository.EtudiantRepository;
import com.app.repository.InscriptionRepository;
import com.app.service.InscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class InscriptionServiceImpl implements InscriptionService {
    
    @Autowired
    private InscriptionRepository inscriptionRepository;
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Override
    public Inscription inscrireEtudiant(Long etudiantId, Long coursId) {
        // Vérifier si l'étudiant existe
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'ID: " + etudiantId));
        
        // Vérifier si le cours existe
        Cours cours = coursRepository.findById(coursId)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec l'ID: " + coursId));
        
        // Vérifier si l'étudiant est déjà inscrit à ce cours
        if (estInscrit(etudiantId, coursId)) {
            throw new RuntimeException("L'étudiant est déjà inscrit à ce cours");
        }
        
        // Vérifier si le cours est ouvert aux inscriptions
        if (!cours.getEstOuvertInscription()) {
            throw new RuntimeException("Ce cours n'est plus ouvert aux inscriptions");
        }
        
        // Vérifier s'il reste des places disponibles
        if (!cours.aDesPlacesDisponibles()) {
            throw new RuntimeException("Plus de places disponibles pour ce cours");
        }
        
        // Vérifier les dates du cours
        if (cours.getDateDebut() != null && cours.getDateFin() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (now.toLocalDate().isAfter(cours.getDateFin())) {
                throw new RuntimeException("Le cours est terminé");
            }
        }
        
        // Créer l'inscription
        Inscription inscription = new Inscription();
        inscription.setEtudiant(etudiant);
        inscription.setCours(cours);
        inscription.setDateInscription(LocalDateTime.now());
        
        // Réduire le nombre de places disponibles
        cours.reduirePlacesDisponibles();
        coursRepository.save(cours);
        
        return inscriptionRepository.save(inscription);
    }
    
    @Override
    public void desinscrireEtudiant(Long etudiantId, Long coursId) {
        Inscription inscription = inscriptionRepository
                .findByEtudiantIdAndCoursId(etudiantId, coursId)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée"));
        
        // Augmenter le nombre de places disponibles
        Cours cours = inscription.getCours();
        cours.augmenterPlacesDisponibles();
        coursRepository.save(cours);
        
        inscriptionRepository.delete(inscription);
    }
    
    @Override
    public void desinscrireById(Long inscriptionId) {
        Inscription inscription = getInscriptionById(inscriptionId);
        desinscrireEtudiant(inscription.getEtudiant().getId(), inscription.getCours().getId());
    }
    
    @Override
    public List<Inscription> getInscriptionsByEtudiant(Long etudiantId) {
        return inscriptionRepository.findInscriptionsByEtudiantOrderByDate(etudiantId);
    }
    
    @Override
    public List<Inscription> getInscriptionsByCours(Long coursId) {
        List<Inscription> inscriptions = inscriptionRepository.findInscriptionsByCoursOrderByDate(coursId);
        System.out.println("Found " + inscriptions.size() + " inscriptions for course " + coursId);
        return inscriptions;
    }
    
    @Override
    public boolean estInscrit(Long etudiantId, Long coursId) {
        return inscriptionRepository.existsByEtudiantIdAndCoursId(etudiantId, coursId);
    }
    
    @Override
    public int getNombreInscriptionsByCours(Long coursId) {
        return inscriptionRepository.countByCoursId(coursId);
    }
    
    @Override
    public int getNombreInscriptionsByEtudiant(Long etudiantId) {
        return inscriptionRepository.countByEtudiantId(etudiantId);
    }
    
    @Override
    public List<Inscription> getAllInscriptions() {
        return inscriptionRepository.findAll();
    }
    
    @Override
    public Inscription getInscriptionById(Long id) {
        return inscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée avec l'ID: " + id));
    }
    
    @Override
    public List<Inscription> getInscriptionsRecent() {
        return inscriptionRepository.findAll().stream()
                .sorted((i1, i2) -> i2.getDateInscription().compareTo(i1.getDateInscription()))
                .limit(10)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Inscription> rechercherInscriptions(String keyword) {
        // Recherche simple - à améliorer avec une recherche plus complexe
        return inscriptionRepository.findAll().stream()
                .filter(inscription -> 
                    inscription.getEtudiant().getNom().toLowerCase().contains(keyword.toLowerCase()) ||
                    inscription.getEtudiant().getPrenom().toLowerCase().contains(keyword.toLowerCase()) ||
                    inscription.getCours().getTitre().toLowerCase().contains(keyword.toLowerCase()) ||
                    inscription.getCours().getCode().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }
}