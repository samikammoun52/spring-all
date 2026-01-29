package com.app.service;


import com.app.model.dto.NoteDTO;
import com.app.model.dto.StatistiqueDTO;
import com.app.model.entity.Note;

import java.util.List;
import java.util.Map;

public interface NoteService {
    
    Note attribuerNote(NoteDTO noteDTO);
    
    Note mettreAJourNote(Long id, NoteDTO noteDTO);
    
    void supprimerNote(Long id);
    
    Note getNoteById(Long id);
    
    List<Note> getAllNotes();
    
    List<Note> getNotesByEtudiant(Long etudiantId);
    
    List<Note> getNotesByCours(Long coursId);
    
    Note getNoteByEtudiantAndCours(Long etudiantId, Long coursId);
    
    boolean existeNotePourEtudiantCours(Long etudiantId, Long coursId);
    
    double getMoyenneEtudiant(Long etudiantId);
    
    double getMoyenneCours(Long coursId);
    
    double getTauxReussiteCours(Long coursId);
    
    StatistiqueDTO getStatistiquesGenerales();
    
    Map<String, Object> getStatistiquesCours(Long coursId);
    
    Map<String, Object> getStatistiquesEtudiant(Long etudiantId);
    
    List<Map<String, Object>> getClassementEtudiants();
    
    List<Map<String, Object>> getClassementCours();
    
    long countNotes();
}