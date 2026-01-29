package com.app.model.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;
 

@Data
public class EmploiDuTempsDTO {
    private Long etudiantId;
    private String etudiantNom;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    
    private List<JourEmploiDuTemps> jours;
    
    @Data
    public static class JourEmploiDuTemps {
        private LocalDate date;
        private String jourSemaine;
        private List<SeanceCoursDTO> seances;
    }
    
    private List<ConflitDTO> conflits;
    
    @Data
    public static class ConflitDTO {
        private String type; // "SALLE", "FORMATEUR", "ETUDIANT"
        private String message;
        private SeanceCoursDTO seance1;
        private SeanceCoursDTO seance2;
    }
}