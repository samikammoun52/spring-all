package com.app.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "seances_cours", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"salle_id", "date_seance", "heure_debut"}),
           @UniqueConstraint(columnNames = {"cours_id", "date_seance", "heure_debut"})
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeanceCours {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cours_id", nullable = false)
    @NotNull(message = "Le cours est obligatoire")
    @JsonIgnoreProperties({"inscriptions", "notes", "seances", "formateur", "hibernateLazyInitializer", "handler"})
    private Cours cours;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salle_id", nullable = false)
    @NotNull(message = "La salle est obligatoire")
    @JsonIgnoreProperties({"seances", "hibernateLazyInitializer", "handler"})
    private Salle salle;
    
    @Column(name = "date_seance", nullable = false)
    @NotNull(message = "La date est obligatoire")
    private LocalDate dateSeance;
    
    @Column(name = "heure_debut", nullable = false)
    @NotNull(message = "L'heure de début est obligatoire")
    private LocalTime heureDebut;
    
    @Column(name = "heure_fin", nullable = false)
    @NotNull(message = "L'heure de fin est obligatoire")
    private LocalTime heureFin;
    
    @Column(name = "type_seance")
    private String typeSeance; // Ex: "Cours magistral", "TP", "TD", "Examen"
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "est_confirme")
    private Boolean estConfirme = false;
    
    // Méthodes utilitaires
    public DayOfWeek getJourSemaine() {
        return dateSeance.getDayOfWeek();
    }
    
    public String getJourSemaineFrancais() {
        DayOfWeek jour = getJourSemaine();
        return switch (jour) {
            case MONDAY -> "Lundi";
            case TUESDAY -> "Mardi";
            case WEDNESDAY -> "Mercredi";
            case THURSDAY -> "Jeudi";
            case FRIDAY -> "Vendredi";
            case SATURDAY -> "Samedi";
            case SUNDAY -> "Dimanche";
        };
    }
    
    public boolean estDansLePasse() {
        LocalDate aujourdhui = LocalDate.now();
        LocalTime maintenant = LocalTime.now();
        
        if (dateSeance.isBefore(aujourdhui)) {
            return true;
        } else if (dateSeance.isEqual(aujourdhui) && heureFin.isBefore(maintenant)) {
            return true;
        }
        return false;
    }
    
    public boolean estEnCours() {
        LocalDate aujourdhui = LocalDate.now();
        LocalTime maintenant = LocalTime.now();
        
        return dateSeance.isEqual(aujourdhui) &&
               !heureDebut.isAfter(maintenant) &&
               !heureFin.isBefore(maintenant);
    }
    
    public boolean estDansLeFutur() {
        LocalDate aujourdhui = LocalDate.now();
        LocalTime maintenant = LocalTime.now();
        
        if (dateSeance.isAfter(aujourdhui)) {
            return true;
        } else if (dateSeance.isEqual(aujourdhui) && heureDebut.isAfter(maintenant)) {
            return true;
        }
        return false;
    }
    
    public boolean chevauche(SeanceCours autreSeance) {
        if (!this.dateSeance.equals(autreSeance.getDateSeance())) {
            return false;
        }
        
        return !this.heureFin.isBefore(autreSeance.getHeureDebut()) &&
               !autreSeance.getHeureFin().isBefore(this.heureDebut);
    }
}
