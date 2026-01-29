package com.app.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SalleDTO {
    private Long id;
    
    @NotBlank(message = "Le numéro de salle est obligatoire")
    private String numero;
    
    @NotBlank(message = "Le nom de la salle est obligatoire")
    private String nom;
    
    @NotNull(message = "La capacité est obligatoire")
    @Positive(message = "La capacité doit être positive")
    private Integer capacite;
    
    private String equipements;
    private Boolean estDisponible = true;
}