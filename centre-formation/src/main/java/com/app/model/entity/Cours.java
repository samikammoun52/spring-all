package com.app.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "cours")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cours {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    @NotBlank(message = "Le code du cours est obligatoire")
    private String code;
    
    @Column(nullable = false)
    @NotBlank(message = "Le titre est obligatoire")
    private String titre;
    
    @Column(length = 1000)
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formateur_id")
    @JsonIgnoreProperties({"cours", "hibernateLazyInitializer", "handler"})
    private Formateur formateur;
    
    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"cours", "etudiant"})
    private List<Inscription> inscriptions = new ArrayList<>();
    
    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"cours", "etudiant"})
    private List<Note> notes = new ArrayList<>();
    
    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"cours", "salle"})
    private List<SeanceCours> seances = new ArrayList<>();
    
    @Column(name = "places_disponibles")
    private Integer placesDisponibles = 30; 

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "est_ouvert_inscription")
    private Boolean estOuvertInscription = true;

    // Ajouter cette méthode
    public boolean aDesPlacesDisponibles() {
        return placesDisponibles > 0 && estOuvertInscription;
    }

    public int getNombreEtudiantsInscrits() {
        return this.inscriptions.size();
    }

    public void reduirePlacesDisponibles() {
        if (this.placesDisponibles > 0) {
            this.placesDisponibles--;
        }
    }

    public void augmenterPlacesDisponibles() {
        this.placesDisponibles++;
    }
    
    public double getMoyenneCours() {
        if (notes == null || notes.isEmpty()) {
            return 0.0;
        }
        return notes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);
    }

    public double getTauxReussite() {
        if (notes == null || notes.isEmpty()) {
            return 0.0;
        }
        long reussis = notes.stream()
                .filter(note -> note.getValeur() >= 10.0)
                .count();
        return (reussis * 100.0) / notes.size();
    }

    public int getNombreNotes() {
        return notes != null ? notes.size() : 0;
    }

    public Note getNotePourEtudiant(Etudiant etudiant) {
        return notes.stream()
                .filter(note -> note.getEtudiant().equals(etudiant))
                .findFirst()
                .orElse(null);
    }
    public List<LocalDate> getDatesSeances() {
        return seances.stream()
                .map(SeanceCours::getDateSeance)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<SeanceCours> getSeancesFutures() {
        return seances.stream()
                .filter(SeanceCours::estDansLeFutur)
                .sorted(Comparator.comparing(SeanceCours::getDateSeance)
                        .thenComparing(SeanceCours::getHeureDebut))
                .collect(Collectors.toList());
    }

    public List<SeanceCours> getSeancesPassees() {
        return seances.stream()
                .filter(SeanceCours::estDansLePasse)
                .sorted(Comparator.comparing(SeanceCours::getDateSeance)
                        .thenComparing(SeanceCours::getHeureDebut))
                .collect(Collectors.toList());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cours cours = (Cours) o;
        return id != null && id.equals(cours.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}