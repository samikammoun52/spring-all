package com.app.model.dto;

import lombok.Data;

@Data
public class StatistiqueDTO {
    // Statistiques générales
    private long totalEtudiants;
    private long totalFormateurs;
    private long totalCours;
    private long totalInscriptions;
    private long totalNotes;
    
    // Moyennes
    private double moyenneGeneraleCentres;
    private double meilleureMoyenne;
    private double pireMoyenne;
    
    // Taux de réussite
    private double tauxReussiteGlobal;
    private int nombreEtudiantsAdmis;
    private int nombreEtudiantsNonAdmis;
    
    // Distribution des notes
    private int notes0_5;
    private int notes5_10;
    private int notes10_15;
    private int notes15_20;
    
    // Cours
    private CoursDTO coursMeilleureMoyenne;
    private CoursDTO coursPireMoyenne;
    private CoursDTO coursPlusSuivi;
    
    // Étudiants
    private EtudiantDTO etudiantMeilleureMoyenne;
    private EtudiantDTO etudiantPireMoyenne;
    
    // Getters pour affichage
    public double getPourcentageAdmis() {
        if (totalEtudiants == 0) return 0;
        return (nombreEtudiantsAdmis * 100.0) / totalEtudiants;
    }
    
    public double getPourcentageNonAdmis() {
        if (totalEtudiants == 0) return 0;
        return (nombreEtudiantsNonAdmis * 100.0) / totalEtudiants;
    }
}