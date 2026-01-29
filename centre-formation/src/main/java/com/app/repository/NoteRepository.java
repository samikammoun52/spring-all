package com.app.repository;


import com.app.model.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    
    List<Note> findByEtudiantId(Long etudiantId);
    
    List<Note> findByCoursId(Long coursId);
    
    Optional<Note> findByEtudiantIdAndCoursId(Long etudiantId, Long coursId);
    
    boolean existsByEtudiantIdAndCoursId(Long etudiantId, Long coursId);
    
    @Query("SELECT n FROM Note n WHERE n.etudiant.id = :etudiantId ORDER BY n.cours.titre")
    List<Note> findNotesByEtudiantOrderByCours(Long etudiantId);
    
    @Query("SELECT n FROM Note n WHERE n.cours.id = :coursId ORDER BY n.etudiant.nom, n.etudiant.prenom")
    List<Note> findNotesByCoursOrderByEtudiant(Long coursId);
    
    @Query("SELECT AVG(n.valeur) FROM Note n")
    Double getMoyenneGenerale();
    
    @Query("SELECT COUNT(n) FROM Note n WHERE n.valeur >= 10")
    Long countNotesAdmis();
    
    @Query("SELECT COUNT(n) FROM Note n WHERE n.valeur < 10")
    Long countNotesNonAdmis();
    
    @Query("SELECT n.cours, AVG(n.valeur) as moyenne FROM Note n GROUP BY n.cours ORDER BY moyenne DESC")
    List<Object[]> getCoursAvecMoyennes();
    
    @Query("SELECT n.etudiant, AVG(n.valeur) as moyenne FROM Note n GROUP BY n.etudiant ORDER BY moyenne DESC")
    List<Object[]> getEtudiantsAvecMoyennes();
    
    @Query("SELECT COUNT(n) FROM Note n WHERE n.valeur BETWEEN 0 AND 4.99")
    Long countNotes0_5();
    
    @Query("SELECT COUNT(n) FROM Note n WHERE n.valeur BETWEEN 5 AND 9.99")
    Long countNotes5_10();
    
    @Query("SELECT COUNT(n) FROM Note n WHERE n.valeur BETWEEN 10 AND 14.99")
    Long countNotes10_15();
    
    @Query("SELECT COUNT(n) FROM Note n WHERE n.valeur BETWEEN 15 AND 20")
    Long countNotes15_20();
    
    @Query("SELECT MAX(n.valeur) FROM Note n")
    Double getNoteMaximale();
    
    @Query("SELECT MIN(n.valeur) FROM Note n")
    Double getNoteMinimale();
}