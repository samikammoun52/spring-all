package com.app.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NoteDTO {
    private Long id;
    
    @NotNull(message = "La valeur est obligatoire")
    @Min(value = 0, message = "La note doit être >= 0")
    @Max(value = 20, message = "La note doit être <= 20")
    private Double valeur;
    
    @NotNull(message = "L'étudiant est obligatoire")
    private Long etudiantId;
    
    @NotNull(message = "Le cours est obligatoire")
    private Long coursId;
    
    private String commentaire;
    
    private String etudiantNom;
    private String coursTitre;
}