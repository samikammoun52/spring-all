package com.app.service.implementation;

import com.app.model.dto.EmploiDuTempsDTO;
import com.app.model.dto.SeanceCoursDTO;
import com.app.model.entity.*;
import com.app.repository.*;
import com.app.service.PlanningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PlanningServiceImpl implements PlanningService {
    
    @Autowired
    private SeanceCoursRepository seanceCoursRepository;
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Autowired
    private SalleRepository salleRepository;
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private FormateurRepository formateurRepository;
    
    @Override
    public SeanceCours planifierSeance(SeanceCoursDTO seanceDTO) {
        // Vérifier les conflits
        List<SeanceCours> conflits = verifierConflits(seanceDTO);
        if (!conflits.isEmpty()) {
            StringBuilder message = new StringBuilder("Conflits détectés : ");
            for (SeanceCours conflit : conflits) {
                message.append(conflit.getCours().getTitre())
                      .append(" le ")
                      .append(conflit.getDateSeance())
                      .append(" (")
                      .append(conflit.getHeureDebut())
                      .append("-")
                      .append(conflit.getHeureFin())
                      .append("), ");
            }
            throw new RuntimeException(message.toString());
        }
        
        // Vérifier la validité des horaires
        if (!seanceDTO.estValide()) {
            throw new RuntimeException("Les horaires ne sont pas valides (8h-20h)");
        }
        
        // Récupérer le cours
        Cours cours = coursRepository.findById(seanceDTO.getCoursId())
                .orElseThrow(() -> new RuntimeException("Cours non trouvé"));
        
        // Récupérer la salle
        Salle salle = salleRepository.findById(seanceDTO.getSalleId())
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));
        
        // Vérifier la capacité
        if (cours.getInscriptions().size() > salle.getCapacite()) {
            throw new RuntimeException("La salle ne peut pas accueillir tous les étudiants inscrits");
        }
        
        // Créer la séance
        SeanceCours seance = new SeanceCours();
        seance.setCours(cours);
        seance.setSalle(salle);
        seance.setDateSeance(seanceDTO.getDateSeance());
        seance.setHeureDebut(seanceDTO.getHeureDebut());
        seance.setHeureFin(seanceDTO.getHeureFin());
        seance.setTypeSeance(seanceDTO.getTypeSeance());
        seance.setDescription(seanceDTO.getDescription());
        seance.setEstConfirme(seanceDTO.getEstConfirme());
        
        return seanceCoursRepository.save(seance);
    }
    
    @Override
    public SeanceCours mettreAJourSeance(Long id, SeanceCoursDTO seanceDTO) {
        SeanceCours seance = getSeanceById(id);
        
        // Vérifier si la séance est déjà passée
        if (seance.estDansLePasse() && seance.getEstConfirme()) {
            throw new RuntimeException("Impossible de modifier une séance déjà confirmée et passée");
        }
        
        // Vérifier les conflits (sauf avec elle-même)
        List<SeanceCours> conflits = verifierConflits(seanceDTO);
        conflits = conflits.stream()
                .filter(c -> !c.getId().equals(id))
                .collect(Collectors.toList());
        
        if (!conflits.isEmpty()) {
            throw new RuntimeException("Conflits détectés lors de la mise à jour");
        }
        
        // Mettre à jour
        if (seanceDTO.getCoursId() != null && !seanceDTO.getCoursId().equals(seance.getCours().getId())) {
            Cours cours = coursRepository.findById(seanceDTO.getCoursId())
                    .orElseThrow(() -> new RuntimeException("Cours non trouvé"));
            seance.setCours(cours);
        }
        
        if (seanceDTO.getSalleId() != null && !seanceDTO.getSalleId().equals(seance.getSalle().getId())) {
            Salle salle = salleRepository.findById(seanceDTO.getSalleId())
                    .orElseThrow(() -> new RuntimeException("Salle non trouvée"));
            seance.setSalle(salle);
        }
        
        seance.setDateSeance(seanceDTO.getDateSeance());
        seance.setHeureDebut(seanceDTO.getHeureDebut());
        seance.setHeureFin(seanceDTO.getHeureFin());
        seance.setTypeSeance(seanceDTO.getTypeSeance());
        seance.setDescription(seanceDTO.getDescription());
        
        if (seanceDTO.getEstConfirme() != null) {
            seance.setEstConfirme(seanceDTO.getEstConfirme());
        }
        
        return seanceCoursRepository.save(seance);
    }
    
    @Override
    public void annulerSeance(Long id) {
        SeanceCours seance = getSeanceById(id);
        
        // Vérifier si la séance est déjà passée
        if (seance.estDansLePasse()) {
            throw new RuntimeException("Impossible d'annuler une séance déjà passée");
        }
        
        seanceCoursRepository.delete(seance);
    }
    
    @Override
    public void confirmerSeance(Long id) {
        SeanceCours seance = getSeanceById(id);
        seance.setEstConfirme(true);
        seanceCoursRepository.save(seance);
    }
    
    @Override
    public SeanceCours getSeanceById(Long id) {
        return seanceCoursRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Séance non trouvée avec l'ID: " + id));
    }
    
    @Override
    public List<SeanceCours> getAllSeances() {
        return seanceCoursRepository.findAll();
    }
    
    @Override
    public List<SeanceCours> getSeancesByCours(Long coursId) {
        return seanceCoursRepository.findByCoursId(coursId);
    }
    
    @Override
    public List<SeanceCours> getSeancesBySalle(Long salleId) {
        return seanceCoursRepository.findBySalleId(salleId);
    }
    
    @Override
    public List<SeanceCours> getSeancesByFormateur(Long formateurId) {
        return seanceCoursRepository.findByFormateurId(formateurId);
    }
    
    @Override
    public List<SeanceCours> getSeancesByEtudiant(Long etudiantId) {
        return seanceCoursRepository.findByEtudiantId(etudiantId);
    }
    
    @Override
    public List<SeanceCours> getSeancesByDate(LocalDate date) {
        return seanceCoursRepository.findByDateSeance(date);
    }
    
    @Override
    public List<SeanceCours> getSeancesByPeriode(LocalDate debut, LocalDate fin) {
        return seanceCoursRepository.findSeancesParPeriode(debut, fin);
    }
    
    @Override
    public List<SeanceCours> getSeancesFutures() {
        return seanceCoursRepository.findSeancesFutures();
    }
    
    @Override
    public List<SeanceCours> getSeancesEnCours() {
        return seanceCoursRepository.findSeancesEnCours();
    }
    
    @Override
    public EmploiDuTempsDTO getEmploiDuTempsEtudiant(Long etudiantId, LocalDate debut, LocalDate fin) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
        
        List<SeanceCours> seances = getSeancesByEtudiant(etudiantId).stream()
                .filter(seance -> !seance.getDateSeance().isBefore(debut) &&
                                 !seance.getDateSeance().isAfter(fin))
                .sorted(Comparator.comparing(SeanceCours::getDateSeance)
                        .thenComparing(SeanceCours::getHeureDebut))
                .collect(Collectors.toList());
        
        return construireEmploiDuTemps(etudiant.getFullName(), seances, debut, fin);
    }
    
    @Override
    public EmploiDuTempsDTO getEmploiDuTempsFormateur(Long formateurId, LocalDate debut, LocalDate fin) {
        Formateur formateur = formateurRepository.findById(formateurId)
                .orElseThrow(() -> new RuntimeException("Formateur non trouvé"));
        
        List<SeanceCours> seances = getSeancesByFormateur(formateurId).stream()
                .filter(seance -> !seance.getDateSeance().isBefore(debut) &&
                                 !seance.getDateSeance().isAfter(fin))
                .sorted(Comparator.comparing(SeanceCours::getDateSeance)
                        .thenComparing(SeanceCours::getHeureDebut))
                .collect(Collectors.toList());
        
        return construireEmploiDuTemps(formateur.getNom(), seances, debut, fin);
    }
    
    private EmploiDuTempsDTO construireEmploiDuTemps(String nom, List<SeanceCours> seances, 
                                                    LocalDate debut, LocalDate fin) {
        EmploiDuTempsDTO emploiDuTemps = new EmploiDuTempsDTO();
        emploiDuTemps.setDateDebut(debut);
        emploiDuTemps.setDateFin(fin);
        
        // Grouper par jour
        Map<LocalDate, List<SeanceCours>> seancesParJour = seances.stream()
                .collect(Collectors.groupingBy(SeanceCours::getDateSeance));
        
        List<EmploiDuTempsDTO.JourEmploiDuTemps> jours = new ArrayList<>();
        
        // Pour chaque jour de la période
        LocalDate date = debut;
        while (!date.isAfter(fin)) {
            EmploiDuTempsDTO.JourEmploiDuTemps jour = new EmploiDuTempsDTO.JourEmploiDuTemps();
            jour.setDate(date);
            jour.setJourSemaine(date.getDayOfWeek().getDisplayName(
                java.time.format.TextStyle.FULL, java.util.Locale.FRENCH));
            
            List<SeanceCours> seancesDuJour = seancesParJour.getOrDefault(date, new ArrayList<>());
            jour.setSeances(convertirSeancesEnDTO(seancesDuJour));
            
            jours.add(jour);
            date = date.plusDays(1);
        }
        
        emploiDuTemps.setJours(jours);
        return emploiDuTemps;
    }
    
    private List<com.app.model.dto.SeanceCoursDTO> convertirSeancesEnDTO(List<SeanceCours> seances) {
        return seances.stream().map(seance -> {
            SeanceCoursDTO dto = new SeanceCoursDTO();
            dto.setId(seance.getId());
            dto.setCoursId(seance.getCours().getId());
            dto.setCoursTitre(seance.getCours().getTitre());
            dto.setCoursCode(seance.getCours().getCode());
            dto.setSalleId(seance.getSalle().getId());
            dto.setSalleNom(seance.getSalle().getNom());
            dto.setDateSeance(seance.getDateSeance());
            dto.setHeureDebut(seance.getHeureDebut());
            dto.setHeureFin(seance.getHeureFin());
            dto.setTypeSeance(seance.getTypeSeance());
            dto.setDescription(seance.getDescription());
            dto.setEstConfirme(seance.getEstConfirme());
            
            if (seance.getCours().getFormateur() != null) {
                dto.setFormateurNom(seance.getCours().getFormateur().getNom());
            }
            
            return dto;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<SeanceCours> verifierConflits(SeanceCoursDTO seanceDTO) {
        List<SeanceCours> conflits = new ArrayList<>();
        
        // Conflits de salle
        List<SeanceCours> conflitsSalle = seanceCoursRepository.findConflitsSalle(
            seanceDTO.getSalleId(), 
            seanceDTO.getDateSeance(),
            seanceDTO.getHeureDebut(),
            seanceDTO.getHeureFin()
        );
        conflits.addAll(conflitsSalle);
        
        // Conflits de formateur
        Cours cours = coursRepository.findById(seanceDTO.getCoursId())
                .orElseThrow(() -> new RuntimeException("Cours non trouvé"));
        
        if (cours.getFormateur() != null) {
            List<SeanceCours> conflitsFormateur = seanceCoursRepository.findConflitsFormateur(
                cours.getFormateur().getId(),
                seanceDTO.getDateSeance(),
                seanceDTO.getHeureDebut(),
                seanceDTO.getHeureFin()
            );
            conflits.addAll(conflitsFormateur);
        }
        
        // Conflits d'étudiants (pour chaque étudiant inscrit)
        for (Inscription inscription : cours.getInscriptions()) {
            List<SeanceCours> conflitsEtudiant = seanceCoursRepository.findConflitsEtudiant(
                inscription.getEtudiant().getId(),
                seanceDTO.getDateSeance(),
                seanceDTO.getHeureDebut(),
                seanceDTO.getHeureFin()
            );
            conflits.addAll(conflitsEtudiant);
        }
        
        return conflits.stream()
                .distinct()
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean salleEstDisponible(Long salleId, LocalDate date, LocalTime debut, LocalTime fin) {
        List<SeanceCours> conflits = seanceCoursRepository.findConflitsSalle(salleId, date, debut, fin);
        return conflits.isEmpty();
    }
    
    @Override
    public boolean formateurEstDisponible(Long formateurId, LocalDate date, LocalTime debut, LocalTime fin) {
        List<SeanceCours> conflits = seanceCoursRepository.findConflitsFormateur(formateurId, date, debut, fin);
        return conflits.isEmpty();
    }
    
    @Override
    public boolean etudiantEstDisponible(Long etudiantId, LocalDate date, LocalTime debut, LocalTime fin) {
        List<SeanceCours> conflits = seanceCoursRepository.findConflitsEtudiant(etudiantId, date, debut, fin);
        return conflits.isEmpty();
    }
    
    @Override
    public Map<String, Object> getStatistiquesPlanning(LocalDate debut, LocalDate fin) {
        Map<String, Object> stats = new HashMap<>();
        
        List<SeanceCours> seances = getSeancesByPeriode(debut, fin);
        
        // Nombre total de séances
        stats.put("nombreSeances", seances.size());
        
        // Séances confirmées vs non confirmées
        long seancesConfirmees = seances.stream().filter(SeanceCours::getEstConfirme).count();
        long seancesNonConfirmees = seances.size() - seancesConfirmees;
        stats.put("seancesConfirmees", seancesConfirmees);
        stats.put("seancesNonConfirmees", seancesNonConfirmees);
        
        // Répartition par type
        Map<String, Long> parType = seances.stream()
                .collect(Collectors.groupingBy(
                    seance -> seance.getTypeSeance() != null ? seance.getTypeSeance() : "Non spécifié",
                    Collectors.counting()
                ));
        stats.put("repartitionParType", parType);
        
        // Jours les plus chargés
        Map<DayOfWeek, Long> parJour = seances.stream()
                .collect(Collectors.groupingBy(
                    SeanceCours::getJourSemaine,
                    Collectors.counting()
                ));
        stats.put("chargeParJour", parJour);
        
        // Salles les plus utilisées
        List<Object[]> sallesOccupees = seanceCoursRepository.findSallesOccupees(debut, fin);
        stats.put("sallesOccupees", sallesOccupees);
        
        return stats;
    }
    
    @Override
    public List<SeanceCours> getSeancesNonConfirmees() {
        return seanceCoursRepository.findSeancesNonConfirmees();
    }
    
    @Override
    public long countSeances() {
        return seanceCoursRepository.count();
    }
}