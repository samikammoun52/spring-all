package com.app.controller.api;

import com.app.model.dto.EtudiantDTO;
import com.app.model.entity.Etudiant;
import com.app.service.EtudiantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/etudiants")
// CORS is handled by API Gateway
@org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','FORMATEUR','ETUDIANT')")
public class EtudiantRestController {
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private com.app.security.JwtUtil jwtUtil;
    
    @GetMapping
    public ResponseEntity<List<Etudiant>> getAllEtudiants() {
        List<Etudiant> etudiants = etudiantService.getAllEtudiants();
        return ResponseEntity.ok(etudiants);
    }
    
    @GetMapping("/{id}")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','FORMATEUR') or (hasRole('ETUDIANT') and #id == principal.id)")
    public ResponseEntity<Etudiant> getEtudiantById(@PathVariable Long id) {
        try {
            Etudiant etudiant = etudiantService.getEtudiantById(id);
            return ResponseEntity.ok(etudiant);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createEtudiant(@Valid @RequestBody EtudiantDTO etudiantDTO) {
        try {
            Etudiant etudiant = etudiantService.createEtudiant(etudiantDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(etudiant);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEtudiant(@PathVariable Long id, 
                                           @Valid @RequestBody EtudiantDTO etudiantDTO) {
        try {
            Etudiant etudiant = etudiantService.updateEtudiant(id, etudiantDTO);
            return ResponseEntity.ok(etudiant);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEtudiant(@PathVariable Long id) {
        try {
            etudiantService.deleteEtudiant(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Etudiant>> searchEtudiants(@RequestParam String keyword) {
        List<Etudiant> etudiants = etudiantService.searchEtudiants(keyword);
        return ResponseEntity.ok(etudiants);
    }
    
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countEtudiants() {
        long count = etudiantService.countEtudiants();
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/me")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<Etudiant> getCurrentEtudiant(@org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails principal) {
        try {
            Etudiant etudiant = etudiantService.getEtudiantByEmail(principal.getUsername());
            return ResponseEntity.ok(etudiant);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/me")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<?> updateCurrentEtudiant(
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails principal,
            @Valid @RequestBody EtudiantDTO etudiantDTO) {
        try {
            String oldEmail = principal.getUsername();
            Etudiant etudiant = etudiantService.getEtudiantByEmail(oldEmail);
            etudiantDTO.setId(etudiant.getId());
            Etudiant updated = etudiantService.updateEtudiant(etudiant.getId(), etudiantDTO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("user", updated);
            
            // If email changed, generate new token
            if (!oldEmail.equals(updated.getEmail())) {
                String newToken = jwtUtil.generateToken(updated.getEmail(), java.util.List.of("ROLE_ETUDIANT"));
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