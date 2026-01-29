package com.app.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class SeanceCoursDTO {
    private Long id;
    
    @NotNull(message = "Le cours est obligatoire")
    private Long coursId;
    
    @NotNull(message = "La salle est obligatoire")
    private Long salleId;
    
    @NotNull(message = "La date est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateSeance;
    
    @NotNull(message = "L'heure de début est obligatoire")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime heureDebut;
    
    @NotNull(message = "L'heure de fin est obligatoire")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime heureFin;
    
    private String typeSeance;
    private String description;
    private Boolean estConfirme = false;
    
    // Pour affichage
    private String coursTitre;
    private String coursCode;
    private String salleNom;
    private String formateurNom;
    
    // Pour validation
    public boolean estValide() {
        return heureFin.isAfter(heureDebut) && 
               !heureDebut.isBefore(LocalTime.of(8, 0)) &&
               !heureFin.isAfter(LocalTime.of(20, 0));
    }
    
    public int getDureeMinutes() {
        return (int) java.time.Duration.between(heureDebut, heureFin).toMinutes();
    }
}