package com.app.service.implementation;

import com.app.model.dto.SalleDTO;
import com.app.model.entity.Salle;
import com.app.repository.SalleRepository;
import com.app.service.SalleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class SalleServiceImpl implements SalleService {
    
    @Autowired
    private SalleRepository salleRepository;
    
    @Override
    public Salle createSalle(SalleDTO salleDTO) {
        // Vérifier si le numéro existe déjà
        if (salleRepository.findByNumero(salleDTO.getNumero()).isPresent()) {
            throw new RuntimeException("Une salle avec ce numéro existe déjà");
        }
        
        Salle salle = new Salle();
        salle.setNumero(salleDTO.getNumero());
        salle.setNom(salleDTO.getNom());
        salle.setCapacite(salleDTO.getCapacite());
        salle.setEquipements(salleDTO.getEquipements());
        salle.setEstDisponible(salleDTO.getEstDisponible());
        
        return salleRepository.save(salle);
    }
    
    @Override
    public Salle updateSalle(Long id, SalleDTO salleDTO) {
        Salle salle = getSalleById(id);
        
        // Vérifier si le nouveau numéro n'est pas déjà utilisé
        if (!salle.getNumero().equals(salleDTO.getNumero()) &&
            salleRepository.findByNumero(salleDTO.getNumero()).isPresent()) {
            throw new RuntimeException("Une autre salle utilise déjà ce numéro");
        }
        
        salle.setNumero(salleDTO.getNumero());
        salle.setNom(salleDTO.getNom());
        salle.setCapacite(salleDTO.getCapacite());
        salle.setEquipements(salleDTO.getEquipements());
        salle.setEstDisponible(salleDTO.getEstDisponible());
        
        return salleRepository.save(salle);
    }
    
    @Override
    public void deleteSalle(Long id) {
        Salle salle = getSalleById(id);
        
        // Vérifier si la salle a des séances planifiées
        if (!salle.getSeances().isEmpty()) {
            throw new RuntimeException("Impossible de supprimer une salle avec des séances planifiées");
        }
        
        salleRepository.delete(salle);
    }
    
    @Override
    public Salle getSalleById(Long id) {
        return salleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salle non trouvée avec l'ID: " + id));
    }
    
    @Override
    public List<Salle> getAllSalles() {
        return salleRepository.findAll();
    }
    
    @Override
    public List<Salle> getSallesDisponibles() {
        return salleRepository.findByEstDisponibleTrue();
    }
    
    @Override
    public List<Salle> getSallesDisponiblesA(LocalDate date, LocalTime heureDebut, LocalTime heureFin) {
        return salleRepository.findSallesDisponiblesA(date, heureDebut, heureFin);
    }
    
    @Override
    public List<Salle> getSallesByCapacite(Integer capaciteMin) {
        return salleRepository.findSallesDisponiblesByCapacite(capaciteMin);
    }
    
    @Override
    public List<Salle> searchSalles(String keyword) {
        return salleRepository.findByNomContainingIgnoreCase(keyword);
    }
    
    @Override
    public List<Salle> getSallesByEquipement(String equipement) {
        return salleRepository.findByEquipement(equipement);
    }
    
    @Override
    public long countSallesDisponibles() {
        return salleRepository.countSallesDisponibles();
    }
    
    @Override
    public void rendreSalleIndisponible(Long id) {
        Salle salle = getSalleById(id);
        salle.setEstDisponible(false);
        salleRepository.save(salle);
    }
    
    @Override
    public void rendreSalleDisponible(Long id) {
        Salle salle = getSalleById(id);
        salle.setEstDisponible(true);
        salleRepository.save(salle);
    }
}