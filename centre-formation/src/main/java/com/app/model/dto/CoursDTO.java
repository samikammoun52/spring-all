package com.app.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CoursDTO {
    private Long id;
    
    @NotBlank(message = "Le code du cours est obligatoire")
    private String code;
    
    @NotBlank(message = "Le titre est obligatoire")
    private String titre;
    
    private String description;
    
    @NotNull(message = "Le formateur est obligatoire")
    private Long formateurId;
    
    private String formateurNom;
    
    @Positive(message = "Le nombre de places doit être positif")
    private Integer placesDisponibles = 30;
    
    private LocalDate dateDebut;
    private LocalDate dateFin;
    
    private Boolean estOuvertInscription = true;
}
