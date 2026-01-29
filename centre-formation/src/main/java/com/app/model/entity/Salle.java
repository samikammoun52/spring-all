package com.app.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "salles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Salle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    @NotBlank(message = "Le numéro de salle est obligatoire")
    private String numero;
    
    @Column(nullable = false)
    @NotBlank(message = "Le nom de la salle est obligatoire")
    private String nom;
    
    @Column(name = "capacite")
    @NotNull(message = "La capacité est obligatoire")
    private Integer capacite;
    
    @Column(name = "equipements")
    private String equipements; // Ex: "Video projecteur, Tableau blanc, Ordinateurs"
    
    @Column(name = "est_disponible")
    private Boolean estDisponible = true;
    
    @OneToMany(mappedBy = "salle", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"salle", "cours"})
    private List<SeanceCours> seances = new ArrayList<>();
    
    public String getDescriptionComplete() {
        return nom + " (Salle " + numero + ", " + capacite + " places)";
    }
}