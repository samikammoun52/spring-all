package com.app.service.implementation;

import com.app.model.dto.CoursDTO;
import com.app.model.entity.Cours;
import com.app.model.entity.Formateur;
import com.app.repository.CoursRepository;
import com.app.repository.FormateurRepository;
import com.app.service.CoursService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CoursServiceImpl implements CoursService {
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Autowired
    private FormateurRepository formateurRepository;
    
    @Override
    public Cours createCours(CoursDTO coursDTO) {
        Cours cours = new Cours();
        updateCoursFromDTO(cours, coursDTO);
        return coursRepository.save(cours);
    }
    
    @Override
    public Cours updateCours(Long id, CoursDTO coursDTO) {
        Cours cours = getCoursById(id);
        updateCoursFromDTO(cours, coursDTO);
        return coursRepository.save(cours);
    }
    
    private void updateCoursFromDTO(Cours cours, CoursDTO coursDTO) {
        cours.setCode(coursDTO.getCode());
        cours.setTitre(coursDTO.getTitre());
        cours.setDescription(coursDTO.getDescription());
        cours.setPlacesDisponibles(coursDTO.getPlacesDisponibles());
        cours.setDateDebut(coursDTO.getDateDebut());
        cours.setDateFin(coursDTO.getDateFin());
        cours.setEstOuvertInscription(coursDTO.getEstOuvertInscription());
        
        // Associer le formateur
        if (coursDTO.getFormateurId() != null) {
            Formateur formateur = formateurRepository.findById(coursDTO.getFormateurId())
                    .orElseThrow(() -> new RuntimeException("Formateur non trouvé"));
            cours.setFormateur(formateur);
        } else {
            cours.setFormateur(null);
        }
    }
    
    @Override
    public void deleteCours(Long id) {
        Cours cours = getCoursById(id);
        
        // Vérifier s'il y a des inscriptions
        if (!cours.getInscriptions().isEmpty()) {
            throw new RuntimeException("Impossible de supprimer ce cours car il a des inscriptions");
        }
        
        coursRepository.delete(cours);
    }
    
    @Override
    public Cours getCoursById(Long id) {
        return coursRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec l'ID: " + id));
    }
    
    @Override
    public List<Cours> getAllCours() {
        return coursRepository.findAll();
    }
    
    @Override
    public List<Cours> getCoursOuvertsInscription() {
        return coursRepository.findCoursOuvertsInscription();
    }
    
    @Override
    public List<Cours> getCoursAvecFormateur() {
        return coursRepository.findCoursOuvertsAvecFormateur();
    }
    
    @Override
    public List<Cours> getCoursSansFormateur() {
        return coursRepository.findCoursWithoutFormateur();
    }
    
    @Override
    public List<Cours> getCoursEnCours() {
        return coursRepository.findCoursEnCours();
    }
    
    @Override
    public List<Cours> getCoursPresqueComplets() {
        return coursRepository.findCoursPresqueComplets();
    }
    
    @Override
    public Cours getCoursByCode(String code) {
        return coursRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + code));
    }
    
    @Override
    public List<Cours> searchCours(String keyword) {
        return coursRepository.findByTitreContainingIgnoreCase(keyword);
    }
    
    @Override
    public List<Cours> getCoursByFormateur(Long formateurId) {
        return coursRepository.findByFormateurId(formateurId);
    }
    
    @Override
    public long countCours() {
        return coursRepository.count();
    }
    
    @Override
    public void ouvrirInscriptions(Long coursId) {
        Cours cours = getCoursById(coursId);
        cours.setEstOuvertInscription(true);
        coursRepository.save(cours);
    }
    
    @Override
    public void fermerInscriptions(Long coursId) {
        Cours cours = getCoursById(coursId);
        cours.setEstOuvertInscription(false);
        coursRepository.save(cours);
    }
    
    @Override
    public void modifierPlacesDisponibles(Long coursId, Integer nouvellesPlaces) {
        Cours cours = getCoursById(coursId);
        if (nouvellesPlaces < cours.getNombreEtudiantsInscrits()) {
            throw new RuntimeException("Le nombre de places ne peut pas être inférieur au nombre d'étudiants inscrits");
        }
        cours.setPlacesDisponibles(nouvellesPlaces);
        coursRepository.save(cours);
    }
}
