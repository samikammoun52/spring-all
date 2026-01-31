package com.app.controller.api;

import com.app.model.dto.CoursDTO;
import com.app.model.entity.Cours;
import com.app.model.entity.Etudiant;
import com.app.model.entity.Inscription;
import com.app.service.CoursService;
import com.app.service.EtudiantService;
import com.app.service.InscriptionService;
import com.app.service.NotificationClientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cours")
// CORS is handled by API Gateway
public class CoursRestController {
    
    @Autowired
    private CoursService coursService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private InscriptionService inscriptionService;
    
    @Autowired
    private com.app.service.FormateurService formateurService;
    
    @Autowired
    private NotificationClientService notificationClientService;
    
    // Helper method to convert Cours entity to CoursDTO
    private CoursDTO convertToDTO(Cours cours) {
        CoursDTO dto = new CoursDTO();
        dto.setId(cours.getId());
        dto.setCode(cours.getCode());
        dto.setTitre(cours.getTitre());
        dto.setDescription(cours.getDescription());
        dto.setPlacesDisponibles(cours.getPlacesDisponibles());
        dto.setDateDebut(cours.getDateDebut());
        dto.setDateFin(cours.getDateFin());
        dto.setEstOuvertInscription(cours.getEstOuvertInscription());
        if (cours.getFormateur() != null) {
            dto.setFormateurId(cours.getFormateur().getId());
            dto.setFormateurNom(cours.getFormateur().getNom() + " " + cours.getFormateur().getPrenom());
        }
        return dto;
    }
    
    private List<CoursDTO> convertToDTOList(List<Cours> coursList) {
        return coursList.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CoursDTO>> getAllCours() {
        List<Cours> cours = coursService.getAllCours();
        return ResponseEntity.ok(convertToDTOList(cours));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getCoursById(@PathVariable Long id) {
        try {
            Cours cours = coursService.getCoursById(id);
            return ResponseEntity.ok(convertToDTO(cours));
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @GetMapping("/code/{code}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getCoursByCode(@PathVariable String code) {
        try {
            Cours cours = coursService.getCoursByCode(code);
            return ResponseEntity.ok(convertToDTO(cours));
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CoursDTO>> searchCours(@RequestParam String keyword) {
        List<Cours> cours = coursService.searchCours(keyword);
        return ResponseEntity.ok(convertToDTOList(cours));
    }
    
    @GetMapping("/formateur/{formateurId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CoursDTO>> getCoursByFormateur(@PathVariable Long formateurId) {
        List<Cours> cours = coursService.getCoursByFormateur(formateurId);
        return ResponseEntity.ok(convertToDTOList(cours));
    }
    
    @GetMapping("/ouverts")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CoursDTO>> getCoursOuverts() {
        List<Cours> cours = coursService.getCoursOuvertsInscription();
        return ResponseEntity.ok(convertToDTOList(cours));
    }
    
    @GetMapping("/en-cours")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CoursDTO>> getCoursEnCours() {
        List<Cours> cours = coursService.getCoursEnCours();
        return ResponseEntity.ok(convertToDTOList(cours));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCours(@Valid @RequestBody CoursDTO coursDTO) {
        try {
            Cours cours = coursService.createCours(coursDTO);
            // Send notification
            notificationClientService.sendNotification("admin@example.com", "Nouveau cours créé", "Le cours " + cours.getTitre() + " a été créé.");
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(cours));
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCours(@PathVariable Long id, @Valid @RequestBody CoursDTO coursDTO) {
        try {
            Cours cours = coursService.updateCours(id, coursDTO);
            return ResponseEntity.ok(convertToDTO(cours));
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCours(@PathVariable Long id) {
        try {
            coursService.deleteCours(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PatchMapping("/{id}/ouvrir-inscriptions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> ouvrirInscriptions(@PathVariable Long id) {
        try {
            coursService.ouvrirInscriptions(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PatchMapping("/{id}/fermer-inscriptions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> fermerInscriptions(@PathVariable Long id) {
        try {
            coursService.fermerInscriptions(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/count")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<Long> countCours() {
        return ResponseEntity.ok(coursService.countCours());
    }
    
    // ============ FORMATEUR ENDPOINTS ============
    
    @GetMapping("/mes-cours-formateur")
    @PreAuthorize("hasRole('FORMATEUR')")
    public ResponseEntity<?> getMesCoursFormateur(Authentication authentication) {
        try {
            String email = authentication.getName();
            com.app.model.entity.Formateur formateur = formateurService.getFormateurByEmail(email);
            if (formateur == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Formateur non trouvé"));
            }
            
            List<Cours> cours = coursService.getCoursByFormateur(formateur.getId());
            return ResponseEntity.ok(convertToDTOList(cours));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    // ============ STUDENT ENDPOINTS ============
    
    @GetMapping("/mes-cours")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<?> getMesCours(Authentication authentication) {
        try {
            String email = authentication.getName();
            Etudiant etudiant = etudiantService.getEtudiantByEmail(email);
            if (etudiant == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Étudiant non trouvé"));
            }
            
            List<Inscription> inscriptions = inscriptionService.getInscriptionsByEtudiant(etudiant.getId());
            List<CoursDTO> cours = inscriptions.stream()
                    .map(inscription -> convertToDTO(inscription.getCours()))
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(cours);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/disponibles")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<?> getCoursDisponibles(Authentication authentication) {
        try {
            String email = authentication.getName();
            Etudiant etudiant = etudiantService.getEtudiantByEmail(email);
            if (etudiant == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Étudiant non trouvé"));
            }
            
            // Get all open courses
            List<Cours> coursOuverts = coursService.getCoursOuvertsInscription();
            
            // Filter out courses already subscribed to
            List<CoursDTO> coursDisponibles = coursOuverts.stream()
                    .filter(cours -> !inscriptionService.estInscrit(etudiant.getId(), cours.getId()))
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(coursDisponibles);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{coursId}/inscrire")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<?> inscrireAuCours(@PathVariable Long coursId, Authentication authentication) {
        try {
            String email = authentication.getName();
            Etudiant etudiant = etudiantService.getEtudiantByEmail(email);
            if (etudiant == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Étudiant non trouvé"));
            }
            
            Inscription inscription = inscriptionService.inscrireEtudiant(etudiant.getId(), coursId);
            // Send notification to student (use existing notification endpoint)
            if (inscription.getEtudiant() != null && inscription.getCours() != null) {
                String to = inscription.getEtudiant().getEmail();
                String subject = "Inscription confirmée: " + inscription.getCours().getTitre();
                String text = "Bonjour " + inscription.getEtudiant().getPrenom() + ",\n\n" +
                        "Votre inscription au cours '" + inscription.getCours().getTitre() + "' est confirmée.";
                if (to != null && !to.isBlank()) {
                    notificationClientService.sendNotification(to, subject, text);
                }
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Inscription réussie",
                "inscriptionId", inscription.getId()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/{coursId}/desinscrire")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<?> desinscrireDuCours(@PathVariable Long coursId, Authentication authentication) {
        try {
            String email = authentication.getName();
            Etudiant etudiant = etudiantService.getEtudiantByEmail(email);
            if (etudiant == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Étudiant non trouvé"));
            }
            
            inscriptionService.desinscrireEtudiant(etudiant.getId(), coursId);
            return ResponseEntity.ok(Map.of("message", "Désinscription réussie"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
