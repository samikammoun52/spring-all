package com.app.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "formateurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Formateur extends User {

    @Column(nullable = false)
    @NotBlank(message = "La spécialité est obligatoire")
    private String specialite;

    @OneToMany(mappedBy = "formateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore // Évite la boucle infinie et la profondeur excessive
    private List<Cours> cours = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.getRole() == null) {
            this.setRole(com.app.model.enumeration.Role.FORMATEUR);
        }
    }

    public List<SeanceCours> getEmploiDuTemps(LocalDate dateDebut, LocalDate dateFin) {
        return this.cours.stream()
                .flatMap(cours -> cours.getSeances().stream())
                .filter(seance -> !seance.getDateSeance().isBefore(dateDebut) &&
                                 !seance.getDateSeance().isAfter(dateFin))
                .sorted(Comparator.comparing(SeanceCours::getDateSeance)
                        .thenComparing(SeanceCours::getHeureDebut))
                .collect(Collectors.toList());
    }

    public List<SeanceCours> getSeancesAujourdhui() {
        LocalDate aujourdhui = LocalDate.now();
        return getEmploiDuTemps(aujourdhui, aujourdhui);
    }
}