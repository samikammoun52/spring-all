package com.app.controller.api;

import com.app.model.dto.SalleDTO;
import com.app.model.entity.Salle;
import com.app.service.SalleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/salles")
// CORS is handled by API Gateway
@org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
public class SalleRestController {
    
    @Autowired
    private SalleService salleService;
    
    @GetMapping
    public ResponseEntity<List<Salle>> getAllSalles() {
        List<Salle> salles = salleService.getAllSalles();
        return ResponseEntity.ok(salles);
    }
    
    @GetMapping("/disponibles")
    public ResponseEntity<List<Salle>> getSallesDisponibles() {
        List<Salle> salles = salleService.getSallesDisponibles();
        return ResponseEntity.ok(salles);
    }
    
    @GetMapping("/disponibles-a")
    public ResponseEntity<List<Salle>> getSallesDisponiblesA(
            @RequestParam String date,
            @RequestParam String heureDebut,
            @RequestParam String heureFin) {
        
        List<Salle> salles = salleService.getSallesDisponiblesA(
            LocalDate.parse(date),
            LocalTime.parse(heureDebut),
            LocalTime.parse(heureFin)
        );
        return ResponseEntity.ok(salles);
    }
    
    @PostMapping
    public ResponseEntity<?> createSalle(@Valid @RequestBody SalleDTO salleDTO) {
        try {
            Salle salle = salleService.createSalle(salleDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(salle);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSalle(@PathVariable Long id, @Valid @RequestBody SalleDTO salleDTO) {
        try {
            Salle salle = salleService.updateSalle(id, salleDTO);
            return ResponseEntity.ok(salle);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSalle(@PathVariable Long id) {
        try {
            salleService.deleteSalle(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/capacite/{capaciteMin}")
    public ResponseEntity<List<Salle>> getSallesByCapacite(@PathVariable Integer capaciteMin) {
        List<Salle> salles = salleService.getSallesByCapacite(capaciteMin);
        return ResponseEntity.ok(salles);
    }
    
    @PostMapping("/{id}/indisponible")
    public ResponseEntity<?> rendreIndisponible(@PathVariable Long id) {
        try {
            salleService.rendreSalleIndisponible(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/{id}/disponible")
    public ResponseEntity<?> rendreDisponible(@PathVariable Long id) {
        try {
            salleService.rendreSalleDisponible(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}