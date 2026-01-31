package com.app.controller.api;

import com.app.model.dto.EmploiDuTempsDTO;
import com.app.model.dto.SeanceCoursDTO;
import com.app.model.entity.Etudiant;
import com.app.model.entity.Inscription;
import com.app.model.entity.SeanceCours;
import com.app.service.EtudiantService;
import com.app.service.FormateurService;
import com.app.service.InscriptionService;
import com.app.service.PlanningService;
import com.app.model.entity.Formateur;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/planning")
// CORS is handled by API Gateway
public class PlanningRestController {
    
    @Autowired
    private PlanningService planningService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private InscriptionService inscriptionService;
    
    @Autowired
    private FormateurService formateurService;
    
    // Convert entity to DTO for safe JSON serialization
    private SeanceCoursDTO convertToDTO(SeanceCours seance) {
        SeanceCoursDTO dto = new SeanceCoursDTO();
        dto.setId(seance.getId());
        dto.setDateSeance(seance.getDateSeance());
        dto.setHeureDebut(seance.getHeureDebut());
        dto.setHeureFin(seance.getHeureFin());
        dto.setTypeSeance(seance.getTypeSeance());
        dto.setDescription(seance.getDescription());
        dto.setEstConfirme(seance.getEstConfirme());
        
        if (seance.getCours() != null) {
            dto.setCoursId(seance.getCours().getId());
            dto.setCoursCode(seance.getCours().getCode());
            dto.setCoursTitre(seance.getCours().getTitre());
            if (seance.getCours().getFormateur() != null) {
                dto.setFormateurNom(seance.getCours().getFormateur().getPrenom() + " " + seance.getCours().getFormateur().getNom());
            }
        }
        
        if (seance.getSalle() != null) {
            dto.setSalleId(seance.getSalle().getId());
            dto.setSalleNom(seance.getSalle().getNom());
        }
        
        return dto;
    }
    
    private List<SeanceCoursDTO> convertToDTOList(List<SeanceCours> seances) {
        return seances.stream().map(this::convertToDTO).collect(java.util.stream.Collectors.toList());
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCoursDTO>> getAllSeances() {
        List<SeanceCours> seances = planningService.getAllSeances();
        return ResponseEntity.ok(convertToDTOList(seances));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<?> getSeanceById(@PathVariable Long id) {
        try {
            SeanceCours seance = planningService.getSeanceById(id);
            return ResponseEntity.ok(convertToDTO(seance));
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<?> createSeance(@Valid @RequestBody SeanceCoursDTO seanceDTO) {
        try {
            SeanceCours seance = planningService.planifierSeance(seanceDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(seance);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<?> updateSeance(@PathVariable Long id, @Valid @RequestBody SeanceCoursDTO seanceDTO) {
        try {
            SeanceCours seance = planningService.mettreAJourSeance(id, seanceDTO);
            return ResponseEntity.ok(seance);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<?> deleteSeance(@PathVariable Long id) {
        try {
            planningService.annulerSeance(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/cours/{coursId}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCoursDTO>> getSeancesByCours(@PathVariable Long coursId) {
        List<SeanceCours> seances = planningService.getSeancesByCours(coursId);
        return ResponseEntity.ok(convertToDTOList(seances));
    }
    
    @GetMapping("/salle/{salleId}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCoursDTO>> getSeancesBySalle(@PathVariable Long salleId) {
        List<SeanceCours> seances = planningService.getSeancesBySalle(salleId);
        return ResponseEntity.ok(convertToDTOList(seances));
    }
    
    @GetMapping("/formateur/{formateurId}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCoursDTO>> getSeancesByFormateur(@PathVariable Long formateurId) {
        List<SeanceCours> seances = planningService.getSeancesByFormateur(formateurId);
        return ResponseEntity.ok(convertToDTOList(seances));
    }
    
    // Endpoint pour le formateur connecté - retourne ses séances à venir
    @GetMapping("/formateur")
    @PreAuthorize("hasRole('FORMATEUR')")
    public ResponseEntity<?> getSeancesFormateurConnecte(Authentication authentication) {
        try {
            String email = authentication.getName();
            Formateur formateur = formateurService.getFormateurByEmail(email);
            List<SeanceCours> seances = planningService.getSeancesByFormateur(formateur.getId());
            
            // Filtrer pour ne garder que les séances à venir
            LocalDate today = LocalDate.now();
            List<SeanceCoursDTO> seancesFutures = seances.stream()
                    .filter(s -> s.getDateSeance() != null && !s.getDateSeance().isBefore(today))
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(seancesFutures);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/etudiant/{etudiantId}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCoursDTO>> getSeancesByEtudiant(@PathVariable Long etudiantId) {
        List<SeanceCours> seances = planningService.getSeancesByEtudiant(etudiantId);
        return ResponseEntity.ok(convertToDTOList(seances));
    }
    
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCoursDTO>> getSeancesByDate(
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<SeanceCours> seances = planningService.getSeancesByDate(date);
        return ResponseEntity.ok(convertToDTOList(seances));
    }
    
    @GetMapping("/periode")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCoursDTO>> getSeancesByPeriode(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate debut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fin) {
        List<SeanceCours> seances = planningService.getSeancesByPeriode(debut, fin);
        return ResponseEntity.ok(convertToDTOList(seances));
    }
    
    @GetMapping("/etudiant/{etudiantId}/emploi-du-temps")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<EmploiDuTempsDTO> getEmploiDuTempsEtudiant(
            @PathVariable Long etudiantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate debut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fin) {
        EmploiDuTempsDTO emploiDuTemps = planningService.getEmploiDuTempsEtudiant(etudiantId, debut, fin);
        return ResponseEntity.ok(emploiDuTemps);
    }
    
    @GetMapping("/formateur/{formateurId}/emploi-du-temps")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<EmploiDuTempsDTO> getEmploiDuTempsFormateur(
            @PathVariable Long formateurId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate debut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fin) {
        EmploiDuTempsDTO emploiDuTemps = planningService.getEmploiDuTempsFormateur(formateurId, debut, fin);
        return ResponseEntity.ok(emploiDuTemps);
    }
    
    @GetMapping("/futures")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCours>> getSeancesFutures() {
        List<SeanceCours> seances = planningService.getSeancesFutures();
        return ResponseEntity.ok(seances);
    }
    
    @GetMapping("/en-cours")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<SeanceCours>> getSeancesEnCours() {
        List<SeanceCours> seances = planningService.getSeancesEnCours();
        return ResponseEntity.ok(seances);
    }
    
    @PostMapping("/verifier-conflits")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<List<SeanceCours>> verifierConflits(@RequestBody SeanceCoursDTO seanceDTO) {
        List<SeanceCours> conflits = planningService.verifierConflits(seanceDTO);
        return ResponseEntity.ok(conflits);
    }
    
    @GetMapping("/disponibilite/salle/{salleId}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<Map<String, Boolean>> checkSalleDisponible(
            @PathVariable Long salleId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") String heureDebut,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") String heureFin) {
        
        boolean disponible = planningService.salleEstDisponible(
            salleId, 
            date, 
            java.time.LocalTime.parse(heureDebut),
            java.time.LocalTime.parse(heureFin)
        );
        
        Map<String, Boolean> response = new HashMap<>();
        response.put("disponible", disponible);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/confirmer")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<?> confirmerSeance(@PathVariable Long id) {
        try {
            planningService.confirmerSeance(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // ============ STUDENT ENDPOINT ============
    
    @GetMapping("/mes-seances")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<?> getMesSeances(Authentication authentication) {
        try {
            String email = authentication.getName();
            Etudiant etudiant = etudiantService.getEtudiantByEmail(email);
            if (etudiant == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Étudiant non trouvé"));
            }
            
            // Get the courses the student is enrolled in
            List<Inscription> inscriptions = inscriptionService.getInscriptionsByEtudiant(etudiant.getId());
            Set<Long> coursIds = inscriptions.stream()
                    .map(i -> i.getCours().getId())
                    .collect(Collectors.toSet());
            
            // Get all seances and filter by enrolled courses
            List<SeanceCours> allSeances = planningService.getAllSeances();
            List<SeanceCours> mesSeances = allSeances.stream()
                    .filter(s -> s.getCours() != null && coursIds.contains(s.getCours().getId()))
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(convertToDTOList(mesSeances));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // ============ FORMATEUR ENDPOINT ============
    
    @GetMapping("/mes-seances-formateur")
    @PreAuthorize("hasRole('FORMATEUR')")
    public ResponseEntity<?> getMesSeancesFormateur(Authentication authentication) {
        try {
            String email = authentication.getName();
            
            // Get all seances and filter by formateur's courses
            List<SeanceCours> allSeances = planningService.getAllSeances();
            List<SeanceCours> mesSeances = allSeances.stream()
                    .filter(s -> s.getCours() != null 
                            && s.getCours().getFormateur() != null 
                            && s.getCours().getFormateur().getEmail().equals(email))
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(convertToDTOList(mesSeances));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}