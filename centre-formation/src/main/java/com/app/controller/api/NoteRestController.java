package com.app.controller.api;

import com.app.model.dto.NoteDTO;
import com.app.model.dto.StatistiqueDTO;
import com.app.model.entity.Note;
import com.app.service.NoteService;
import com.app.service.NotificationClientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
// CORS is handled by API Gateway
public class NoteRestController {
    
    @Autowired
    private NoteService noteService;

    @Autowired
    private NotificationClientService notificationClientService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<Note>> getAllNotes() {
        List<Note> notes = noteService.getAllNotes();
        return ResponseEntity.ok(notes);
    }
    
    // ============ ETUDIANT ENDPOINT - must be before /{id} ============
    @GetMapping("/mes-notes-etudiant")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<?> getMesNotesEtudiant(org.springframework.security.core.Authentication authentication) {
        try {
            String email = authentication.getName();
            // Get notes for this student
            List<Note> allNotes = noteService.getAllNotes();
            List<Map<String, Object>> result = new java.util.ArrayList<>();
            
            for (Note note : allNotes) {
                if (note.getEtudiant() != null && note.getEtudiant().getEmail().equals(email)) {
                    Map<String, Object> dto = new HashMap<>();
                    dto.put("id", note.getId());
                    dto.put("valeur", note.getValeur());
                    dto.put("dateAttribution", note.getDateAttribution());
                    
                    if (note.getCours() != null) {
                        Map<String, Object> coursDto = new HashMap<>();
                        coursDto.put("id", note.getCours().getId());
                        coursDto.put("code", note.getCours().getCode());
                        coursDto.put("titre", note.getCours().getTitre());
                        dto.put("cours", coursDto);
                    }
                    
                    result.add(dto);
                }
            }
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<?> getNoteById(@PathVariable Long id) {
        try {
            Note note = noteService.getNoteById(id);
            return ResponseEntity.ok(note);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<?> createNote(@Valid @RequestBody NoteDTO noteDTO) {
        try {
            Note note = noteService.attribuerNote(noteDTO);
            // Notify student
            if (note.getEtudiant() != null && note.getCours() != null) {
                String to = note.getEtudiant().getEmail();
                String subject = "Nouvelle note: " + note.getCours().getTitre();
                String text = "Bonjour " + note.getEtudiant().getPrenom() + ",\n\n" +
                        "Une nouvelle note vous a été attribuée pour le cours '" + note.getCours().getTitre() + "': " + note.getValeur() + ".";
                if (to != null && !to.isBlank()) {
                    notificationClientService.sendNotification(to, subject, text);
                }
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(note);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<?> updateNote(@PathVariable Long id, @Valid @RequestBody NoteDTO noteDTO) {
        try {
            Note note = noteService.mettreAJourNote(id, noteDTO);
            // Notify student about update
            if (note.getEtudiant() != null && note.getCours() != null) {
                String to = note.getEtudiant().getEmail();
                String subject = "Note mise à jour: " + note.getCours().getTitre();
                String text = "Bonjour " + note.getEtudiant().getPrenom() + ",\n\n" +
                        "Votre note pour le cours '" + note.getCours().getTitre() + "' a été mise à jour: " + note.getValeur() + ".";
                if (to != null && !to.isBlank()) {
                    notificationClientService.sendNotification(to, subject, text);
                }
            }
            return ResponseEntity.ok(note);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<?> deleteNote(@PathVariable Long id) {
        try {
            noteService.supprimerNote(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/etudiant/{etudiantId}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<Note>> getNotesByEtudiant(@PathVariable Long etudiantId) {
        List<Note> notes = noteService.getNotesByEtudiant(etudiantId);
        return ResponseEntity.ok(notes);
    }
    
    @GetMapping("/cours/{coursId}")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<List<Map<String, Object>>> getNotesByCours(@PathVariable Long coursId) {
        List<Note> notes = noteService.getNotesByCours(coursId);
        
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Note note : notes) {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", note.getId());
            dto.put("valeur", note.getValeur());
            dto.put("dateAttribution", note.getDateAttribution());
            
            if (note.getEtudiant() != null) {
                Map<String, Object> etudiantDto = new HashMap<>();
                etudiantDto.put("id", note.getEtudiant().getId());
                etudiantDto.put("nom", note.getEtudiant().getNom());
                etudiantDto.put("prenom", note.getEtudiant().getPrenom());
                etudiantDto.put("email", note.getEtudiant().getEmail());
                etudiantDto.put("matricule", note.getEtudiant().getMatricule());
                dto.put("etudiant", etudiantDto);
            }
            
            if (note.getCours() != null) {
                Map<String, Object> coursDto = new HashMap<>();
                coursDto.put("id", note.getCours().getId());
                coursDto.put("code", note.getCours().getCode());
                coursDto.put("titre", note.getCours().getTitre());
                dto.put("cours", coursDto);
            }
            
            result.add(dto);
        }
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/etudiant/{etudiantId}/moyenne")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<Map<String, Double>> getMoyenneEtudiant(@PathVariable Long etudiantId) {
        double moyenne = noteService.getMoyenneEtudiant(etudiantId);
        Map<String, Double> response = new HashMap<>();
        response.put("moyenne", moyenne);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/cours/{coursId}/moyenne")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
    public ResponseEntity<Map<String, Double>> getMoyenneCours(@PathVariable Long coursId) {
        double moyenne = noteService.getMoyenneCours(coursId);
        Map<String, Double> response = new HashMap<>();
        response.put("moyenne", moyenne);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/cours/{coursId}/taux-reussite")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<Map<String, Double>> getTauxReussiteCours(@PathVariable Long coursId) {
        double tauxReussite = noteService.getTauxReussiteCours(coursId);
        Map<String, Double> response = new HashMap<>();
        response.put("tauxReussite", tauxReussite);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/statistiques")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<StatistiqueDTO> getStatistiques() {
        StatistiqueDTO stats = noteService.getStatistiquesGenerales();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/classement/etudiants")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<List<Map<String, Object>>> getClassementEtudiants() {
        List<Map<String, Object>> classement = noteService.getClassementEtudiants();
        return ResponseEntity.ok(classement);
    }
    
    @GetMapping("/classement/cours")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<List<Map<String, Object>>> getClassementCours() {
        List<Map<String, Object>> classement = noteService.getClassementCours();
        return ResponseEntity.ok(classement);
    }
    
    @GetMapping("/distribution")
    @PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
    public ResponseEntity<Map<String, Integer>> getDistributionNotes() {
        StatistiqueDTO stats = noteService.getStatistiquesGenerales();
        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("notes0_5", stats.getNotes0_5());
        distribution.put("notes5_10", stats.getNotes5_10());
        distribution.put("notes10_15", stats.getNotes10_15());
        distribution.put("notes15_20", stats.getNotes15_20());
        return ResponseEntity.ok(distribution);
    }
    
    // ============ FORMATEUR ENDPOINTS ============
    
    @GetMapping("/mes-notes-formateur")
    @PreAuthorize("hasRole('FORMATEUR')")
    public ResponseEntity<?> getMesNotesFormateur(org.springframework.security.core.Authentication authentication) {
        try {
            String email = authentication.getName();
            // Get notes for courses taught by this formateur
            List<Note> allNotes = noteService.getAllNotes();
            List<Note> formateurNotes = allNotes.stream()
                    .filter(note -> note.getCours() != null 
                            && note.getCours().getFormateur() != null 
                            && note.getCours().getFormateur().getEmail().equals(email))
                    .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(formateurNotes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}