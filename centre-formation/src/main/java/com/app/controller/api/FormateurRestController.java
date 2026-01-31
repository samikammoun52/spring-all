package com.app.controller.api;

import com.app.model.dto.FormateurDTO;
import com.app.model.entity.Formateur;
import com.app.service.FormateurService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/formateurs")
// CORS is handled by API Gateway
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','FORMATEUR')")
public class FormateurRestController {
    
    @Autowired
    private FormateurService formateurService;
    
    @Autowired
    private com.app.security.JwtUtil jwtUtil;
    
    @GetMapping
    public ResponseEntity<List<Formateur>> getAllFormateurs() {
        List<Formateur> formateurs = formateurService.getAllFormateurs();
        return ResponseEntity.ok(formateurs);
    }
    
    @GetMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN') or (hasRole('FORMATEUR') and #id == principal.id)")
    public ResponseEntity<?> getFormateurById(@PathVariable Long id) {
        try {
            Formateur formateur = formateurService.getFormateurById(id);
            return ResponseEntity.ok(formateur);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createFormateur(@Valid @RequestBody FormateurDTO formateurDTO) {
        try {
            Formateur formateur = formateurService.createFormateur(formateurDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(formateur);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFormateur(@PathVariable Long id, 
                                             @Valid @RequestBody FormateurDTO formateurDTO) {
        try {
            Formateur formateur = formateurService.updateFormateur(id, formateurDTO);
            return ResponseEntity.ok(formateur);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFormateur(@PathVariable Long id) {
        try {
            formateurService.deleteFormateur(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Formateur>> searchFormateurs(@RequestParam String keyword) {
        List<Formateur> formateurs = formateurService.searchFormateurs(keyword);
        return ResponseEntity.ok(formateurs);
    }
    
    @GetMapping("/specialite/{specialite}")
    public ResponseEntity<List<Formateur>> getFormateursBySpecialite(@PathVariable String specialite) {
        List<Formateur> formateurs = formateurService.findBySpecialite(specialite);
        return ResponseEntity.ok(formateurs);
    }
    
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countFormateurs() {
        long count = formateurService.countFormateurs();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/specialites")
    public ResponseEntity<List<String>> getAllSpecialites() {
        List<String> specialites = ((com.app.service.implementation.FormateurServiceImpl) formateurService)
                .getAllSpecialites();
        return ResponseEntity.ok(specialites);
    }
    
    @GetMapping("/{id}/cours")
    public ResponseEntity<?> getCoursByFormateur(@PathVariable Long id) {
        try {
            Formateur formateur = formateurService.getFormateurById(id);
            return ResponseEntity.ok(formateur.getCours());
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @GetMapping("/me")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('FORMATEUR')")
    public ResponseEntity<Formateur> getCurrentFormateur(@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails principal) {
        try {
            Formateur formateur = formateurService.getFormateurByEmail(principal.getUsername());
            return ResponseEntity.ok(formateur);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/me")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('FORMATEUR')")
    public ResponseEntity<?> updateCurrentFormateur(
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails principal,
            @Valid @RequestBody FormateurDTO formateurDTO) {
        try {
            String oldEmail = principal.getUsername();
            Formateur formateur = formateurService.getFormateurByEmail(oldEmail);
            formateurDTO.setId(formateur.getId());
            Formateur updated = formateurService.updateFormateur(formateur.getId(), formateurDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("user", updated);
            
            // If email changed, generate new token
            if (!oldEmail.equals(updated.getEmail())) {
                String newToken = jwtUtil.generateToken(updated.getEmail(), java.util.List.of("ROLE_FORMATEUR"));
                response.put("token", newToken);
                response.put("emailChanged", true);
            } else {
                response.put("emailChanged", false);
            }
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}