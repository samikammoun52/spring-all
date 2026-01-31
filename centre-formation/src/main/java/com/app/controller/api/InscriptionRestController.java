package com.app.controller.api;

import com.app.model.dto.InscriptionDTO;
import com.app.model.entity.Inscription;
import com.app.service.InscriptionService;
import com.app.service.NotificationClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inscriptions")
// CORS is handled by API Gateway
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ETUDIANT','FORMATEUR')")
public class InscriptionRestController {
    
    @Autowired
    private InscriptionService inscriptionService;

    @Autowired
    private NotificationClientService notificationClientService;
    
    @GetMapping
    public ResponseEntity<List<Inscription>> getAllInscriptions() {
        List<Inscription> inscriptions = inscriptionService.getAllInscriptions();
        return ResponseEntity.ok(inscriptions);
    }
    
    @PostMapping
    public ResponseEntity<?> createInscription(@RequestBody InscriptionDTO inscriptionDTO) {
        try {
            Inscription inscription = inscriptionService.inscrireEtudiant(
                inscriptionDTO.getEtudiantId(), 
                inscriptionDTO.getCoursId()
            );
            // Send notification to student
            if (inscription.getEtudiant() != null && inscription.getCours() != null) {
                String to = inscription.getEtudiant().getEmail();
                String subject = "Inscription confirmée: " + inscription.getCours().getTitre();
                String text = "Bonjour " + inscription.getEtudiant().getPrenom() + ",\n\n" +
                        "Votre inscription au cours '" + inscription.getCours().getTitre() + "' est confirmée.";
                if (to != null && !to.isBlank()) {
                    notificationClientService.sendNotification(to, subject, text);
                }
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(inscription);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInscription(@PathVariable Long id) {
        try {
            inscriptionService.desinscrireById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/etudiant/{etudiantId}")
    public ResponseEntity<List<Inscription>> getInscriptionsByEtudiant(@PathVariable Long etudiantId) {
        List<Inscription> inscriptions = inscriptionService.getInscriptionsByEtudiant(etudiantId);
        return ResponseEntity.ok(inscriptions);
    }
    
    @GetMapping("/cours/{coursId}")
    public ResponseEntity<List<Map<String, Object>>> getInscriptionsByCours(@PathVariable Long coursId) {
        List<Inscription> inscriptions = inscriptionService.getInscriptionsByCours(coursId);
        System.out.println("Returning " + inscriptions.size() + " inscriptions for course " + coursId);
        
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Inscription inscription : inscriptions) {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", inscription.getId());
            dto.put("dateInscription", inscription.getDateInscription());
            
            if (inscription.getEtudiant() != null) {
                Map<String, Object> etudiantDto = new HashMap<>();
                etudiantDto.put("id", inscription.getEtudiant().getId());
                etudiantDto.put("nom", inscription.getEtudiant().getNom());
                etudiantDto.put("prenom", inscription.getEtudiant().getPrenom());
                etudiantDto.put("email", inscription.getEtudiant().getEmail());
                etudiantDto.put("matricule", inscription.getEtudiant().getMatricule());
                dto.put("etudiant", etudiantDto);
            }
            
            if (inscription.getCours() != null) {
                Map<String, Object> coursDto = new HashMap<>();
                coursDto.put("id", inscription.getCours().getId());
                coursDto.put("code", inscription.getCours().getCode());
                coursDto.put("titre", inscription.getCours().getTitre());
                dto.put("cours", coursDto);
            }
            
            result.add(dto);
        }
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/count/cours/{coursId}")
    public ResponseEntity<Map<String, Integer>> countInscriptionsByCours(@PathVariable Long coursId) {
        int count = inscriptionService.getNombreInscriptionsByCours(coursId);
        Map<String, Integer> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/count/etudiant/{etudiantId}")
    public ResponseEntity<Map<String, Integer>> countInscriptionsByEtudiant(@PathVariable Long etudiantId) {
        int count = inscriptionService.getNombreInscriptionsByEtudiant(etudiantId);
        Map<String, Integer> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/inscrire")
    public ResponseEntity<?> inscrire(@RequestBody Map<String, Long> request) {
        try {
            Long etudiantId = request.get("etudiantId");
            Long coursId = request.get("coursId");
            
            Inscription inscription = inscriptionService.inscrireEtudiant(etudiantId, coursId);
            if (inscription.getEtudiant() != null && inscription.getCours() != null) {
                String to = inscription.getEtudiant().getEmail();
                String subject = "Inscription confirmée: " + inscription.getCours().getTitre();
                String text = "Bonjour " + inscription.getEtudiant().getPrenom() + ",\n\n" +
                        "Votre inscription au cours '" + inscription.getCours().getTitre() + "' est confirmée.";
                if (to != null && !to.isBlank()) {
                    notificationClientService.sendNotification(to, subject, text);
                }
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(inscription);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/desinscrire/{etudiantId}/{coursId}")
    public ResponseEntity<?> desinscrire(@PathVariable Long etudiantId, @PathVariable Long coursId) {
        try {
            inscriptionService.desinscrireEtudiant(etudiantId, coursId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}