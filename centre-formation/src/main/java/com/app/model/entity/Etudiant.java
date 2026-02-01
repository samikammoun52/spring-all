package com.app.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "etudiants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Etudiant extends User {

    @Column(unique = true, nullable = false)
    @NotBlank(message = "Le matricule est obligatoire")
    private String matricule;

    @Column(name = "date_inscription")
    private LocalDate dateInscription;

    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore // Évite la boucle infinie
    private List<Inscription> inscriptions = new ArrayList<>();

    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore // Évite la boucle infinie
    private List<Note> notes = new ArrayList<>();

    @PrePersist
            
    protected void onCreate() {
        if (dateInscription == null) {
            dateInscription = LocalDate.now();
        }
        if (this.getRole() == null) {
            this.setRole(com.app.model.enumeration.Role.ETUDIANT);
        }
    }
    
    public String getFullName() {
        return prenom + " " + nom;
    }
    
    public boolean estInscritAuCours(Cours cours) {
        if (this.inscriptions == null || cours == null || cours.getId() == null) {
            return false;
        }
        return this.inscriptions.stream()
                .anyMatch(inscription -> inscription.getCours() != null 
                        && inscription.getCours().getId() != null
                        && inscription.getCours().getId().equals(cours.getId()));
    }

    public int getNombreCoursInscrits() {
        return this.inscriptions.size();
    }
    
    public double getMoyenneGenerale() {
        if (notes == null || notes.isEmpty()) {
            return 0.0;
        }
        return notes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);
    }

    public int getNombreNotes() {
        return notes != null ? notes.size() : 0;
    }

    public boolean aNotePourCours(Cours cours) {
        return notes.stream()
                .anyMatch(note -> note.getCours().equals(cours));
    }

    public Note getNotePourCours(Cours cours) {
        return notes.stream()
                .filter(note -> note.getCours().equals(cours))
                .findFirst()
                .orElse(null);
    }
    
    public List<SeanceCours> getEmploiDuTemps(LocalDate dateDebut, LocalDate dateFin) {
        return this.inscriptions.stream()
                .flatMap(inscription -> inscription.getCours().getSeances().stream())
                .filter(seance -> !seance.getDateSeance().isBefore(dateDebut) &&
                                 !seance.getDateSeance().isAfter(dateFin))
                .sorted(Comparator.comparing(SeanceCours::getDateSeance)
                        .thenComparing(SeanceCours::getHeureDebut))
                .collect(Collectors.toList());
    }

    public List<SeanceCours> getEmploiDuTempsSemaine(LocalDate date) {
        LocalDate lundi = date.with(DayOfWeek.MONDAY);
        LocalDate vendredi = date.with(DayOfWeek.FRIDAY);
        return getEmploiDuTemps(lundi, vendredi);
    }

    public List<SeanceCours> getSeancesAujourdhui() {
        LocalDate aujourdhui = LocalDate.now();
        return getEmploiDuTemps(aujourdhui, aujourdhui);
    }
}