package com.app.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InscriptionDTO {
    private Long id;
    
    @NotNull(message = "L'étudiant est obligatoire")
    private Long etudiantId;
    
    @NotNull(message = "Le cours est obligatoire")
    private Long coursId;
    
    private String etudiantNom;
    private String coursTitre;
}