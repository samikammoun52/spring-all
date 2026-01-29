package com.app.service.implementation;

import com.app.model.dto.NoteDTO;
import com.app.model.dto.StatistiqueDTO;
import com.app.model.entity.Cours;
import com.app.model.entity.Etudiant;
import com.app.model.entity.Note;
import com.app.repository.CoursRepository;
import com.app.repository.EtudiantRepository;
import com.app.repository.NoteRepository;
import com.app.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
 
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class NoteServiceImpl implements NoteService {
    
    @Autowired
    private NoteRepository noteRepository;
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Override
public Note attribuerNote(NoteDTO noteDTO) {
    // Vérifier si l'étudiant existe et charger ses inscriptions
    Etudiant etudiant = etudiantRepository.findByIdWithInscriptions(noteDTO.getEtudiantId())
            .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'ID: " + noteDTO.getEtudiantId()));
    
    // Vérifier si le cours existe
    Cours cours = coursRepository.findById(noteDTO.getCoursId())
            .orElseThrow(() -> new RuntimeException("Cours non trouvé avec l'ID: " + noteDTO.getCoursId()));
    
    // Vérifier si l'étudiant est inscrit au cours
    if (!etudiant.estInscritAuCours(cours)) {
        throw new RuntimeException("L'étudiant n'est pas inscrit à ce cours");
    }
    
    // Vérifier si une note existe déjà pour cet étudiant dans ce cours
    Optional<Note> noteExistante = noteRepository.findByEtudiantIdAndCoursId(
            noteDTO.getEtudiantId(), noteDTO.getCoursId());
    
    if (noteExistante.isPresent()) {
        // Mettre à jour la note existante
        Note note = noteExistante.get();
        note.setValeur(noteDTO.getValeur());
        note.setDateAttribution(LocalDate.now()); // Mettre à jour la date
        return noteRepository.save(note);
    } else {
        // Créer une nouvelle note
        Note note = new Note();
        note.setValeur(noteDTO.getValeur());
        note.setEtudiant(etudiant);
        note.setCours(cours);
        note.setDateAttribution(LocalDate.now());
        
        return noteRepository.save(note);
    }
}
    
    @Override
    public Note mettreAJourNote(Long id, NoteDTO noteDTO) {
        Note note = getNoteById(id);
        
        // Vérifier les limites
        if (noteDTO.getValeur() < 0 || noteDTO.getValeur() > 20) {
            throw new RuntimeException("La note doit être entre 0 et 20");
        }
        
        note.setValeur(noteDTO.getValeur());
        note.setDateAttribution(LocalDate.now());
        
        return noteRepository.save(note);
    }
    
    @Override
    public void supprimerNote(Long id) {
        Note note = getNoteById(id);
        noteRepository.delete(note);
    }
    
    @Override
    public Note getNoteById(Long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note non trouvée avec l'ID: " + id));
    }
    
    @Override
    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }
    
    @Override
    public List<Note> getNotesByEtudiant(Long etudiantId) {
        return noteRepository.findNotesByEtudiantOrderByCours(etudiantId);
    }
    
    @Override
    public List<Note> getNotesByCours(Long coursId) {
        return noteRepository.findNotesByCoursOrderByEtudiant(coursId);
    }
    
    @Override
    public Note getNoteByEtudiantAndCours(Long etudiantId, Long coursId) {
        return noteRepository.findByEtudiantIdAndCoursId(etudiantId, coursId)
                .orElseThrow(() -> new RuntimeException("Note non trouvée"));
    }
    
    @Override
    public boolean existeNotePourEtudiantCours(Long etudiantId, Long coursId) {
        return noteRepository.existsByEtudiantIdAndCoursId(etudiantId, coursId);
    }
    
    @Override
    public double getMoyenneEtudiant(Long etudiantId) {
        List<Note> notes = getNotesByEtudiant(etudiantId);
        if (notes.isEmpty()) {
            return 0.0;
        }
        
        return notes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);
    }
    
    @Override
    public double getMoyenneCours(Long coursId) {
        List<Note> notes = getNotesByCours(coursId);
        if (notes.isEmpty()) {
            return 0.0;
        }
        
        return notes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);
    }
    
    @Override
    public double getTauxReussiteCours(Long coursId) {
        List<Note> notes = getNotesByCours(coursId);
        if (notes.isEmpty()) {
            return 0.0;
        }
        
        long reussis = notes.stream()
                .filter(note -> note.getValeur() >= 10.0)
                .count();
        
        return (reussis * 100.0) / notes.size();
    }
    
    @Override
    public StatistiqueDTO getStatistiquesGenerales() {
        StatistiqueDTO stats = new StatistiqueDTO();
        
        // Récupérer les données
        List<Note> toutesNotes = getAllNotes();
        List<Etudiant> tousEtudiants = etudiantRepository.findAll();
        List<Cours> tousCours = coursRepository.findAll();
        
        // Calculer les totaux
        stats.setTotalNotes(toutesNotes.size());
        stats.setTotalEtudiants(tousEtudiants.size());
        stats.setTotalCours(tousCours.size());
        
        // Moyenne générale du centre
        Double moyenneGenerale = noteRepository.getMoyenneGenerale();
        stats.setMoyenneGeneraleCentres(moyenneGenerale != null ? moyenneGenerale : 0.0);
        
        // Taux de réussite global
        Long admis = noteRepository.countNotesAdmis();
        Long nonAdmis = noteRepository.countNotesNonAdmis();
        long total = admis + nonAdmis;
        
        stats.setNombreEtudiantsAdmis(admis != null ? admis.intValue() : 0);
        stats.setNombreEtudiantsNonAdmis(nonAdmis != null ? nonAdmis.intValue() : 0);
        stats.setTauxReussiteGlobal(total > 0 ? (admis * 100.0) / total : 0.0);
        
        // Distribution des notes
        stats.setNotes0_5(noteRepository.countNotes0_5() != null ? noteRepository.countNotes0_5().intValue() : 0);
        stats.setNotes5_10(noteRepository.countNotes5_10() != null ? noteRepository.countNotes5_10().intValue() : 0);
        stats.setNotes10_15(noteRepository.countNotes10_15() != null ? noteRepository.countNotes10_15().intValue() : 0);
        stats.setNotes15_20(noteRepository.countNotes15_20() != null ? noteRepository.countNotes15_20().intValue() : 0);
        
        // Meilleure et pire note
        Double noteMax = noteRepository.getNoteMaximale();
        Double noteMin = noteRepository.getNoteMinimale();
        stats.setMeilleureMoyenne(noteMax != null ? noteMax : 0.0);
        stats.setPireMoyenne(noteMin != null ? noteMin : 0.0);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getStatistiquesCours(Long coursId) {
        Map<String, Object> stats = new HashMap<>();
        
        Cours cours = coursRepository.findById(coursId)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé"));
        
        List<Note> notes = getNotesByCours(coursId);
        
        // Calculs
        double moyenne = getMoyenneCours(coursId);
        double tauxReussite = getTauxReussiteCours(coursId);
        
        // Distribution
        int notes0_5 = (int) notes.stream().filter(n -> n.getValeur() < 5).count();
        int notes5_10 = (int) notes.stream().filter(n -> n.getValeur() >= 5 && n.getValeur() < 10).count();
        int notes10_15 = (int) notes.stream().filter(n -> n.getValeur() >= 10 && n.getValeur() < 15).count();
        int notes15_20 = (int) notes.stream().filter(n -> n.getValeur() >= 15).count();
        
        // Meilleure et pire note
        double meilleureNote = notes.stream().mapToDouble(Note::getValeur).max().orElse(0.0);
        double pireNote = notes.stream().mapToDouble(Note::getValeur).min().orElse(0.0);
        
        // Remplir les statistiques
        stats.put("cours", cours);
        stats.put("nombreNotes", notes.size());
        stats.put("moyenne", moyenne);
        stats.put("tauxReussite", tauxReussite);
        stats.put("meilleureNote", meilleureNote);
        stats.put("pireNote", pireNote);
        stats.put("notes0_5", notes0_5);
        stats.put("notes5_10", notes5_10);
        stats.put("notes10_15", notes10_15);
        stats.put("notes15_20", notes15_20);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getStatistiquesEtudiant(Long etudiantId) {
        Map<String, Object> stats = new HashMap<>();
        
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
        
        List<Note> notes = getNotesByEtudiant(etudiantId);
        
        // Calculs
        double moyenne = getMoyenneEtudiant(etudiantId);
        int nombreNotes = notes.size();
        int nombreCoursInscrits = etudiant.getInscriptions().size();
        
        // Notes par cours
        List<Map<String, Object>> notesParCours = new ArrayList<>();
        for (Note note : notes) {
            Map<String, Object> noteInfo = new HashMap<>();
            noteInfo.put("cours", note.getCours().getTitre());
            noteInfo.put("note", note.getValeur());
            noteInfo.put("date", note.getDateAttribution());
            noteInfo.put("statut", note.getValeur() >= 10 ? "Admis" : "Non admis");
            notesParCours.add(noteInfo);
        }
        
        // Remplir les statistiques
        stats.put("etudiant", etudiant);
        stats.put("moyenne", moyenne);
        stats.put("nombreNotes", nombreNotes);
        stats.put("nombreCoursInscrits", nombreCoursInscrits);
        stats.put("notesParCours", notesParCours);
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getClassementEtudiants() {
        List<Etudiant> etudiants = etudiantRepository.findAll();
        
        return etudiants.stream()
                .filter(etudiant -> !etudiant.getNotes().isEmpty())
                .map(etudiant -> {
                    Map<String, Object> classement = new HashMap<>();
                    double moyenne = etudiant.getMoyenneGenerale();
                    classement.put("etudiant", etudiant);
                    classement.put("moyenne", moyenne);
                    classement.put("nombreNotes", etudiant.getNotes().size());
                    classement.put("statut", moyenne >= 10 ? "Admis" : "Non admis");
                    return classement;
                })
                .sorted((e1, e2) -> Double.compare((Double) e2.get("moyenne"), (Double) e1.get("moyenne")))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Map<String, Object>> getClassementCours() {
        List<Cours> cours = coursRepository.findAll();
        
        return cours.stream()
                .filter(c -> !c.getNotes().isEmpty())
                .map(c -> {
                    Map<String, Object> classement = new HashMap<>();
                    double moyenne = c.getMoyenneCours();
                    double tauxReussite = c.getTauxReussite();
                    classement.put("cours", c);
                    classement.put("moyenne", moyenne);
                    classement.put("tauxReussite", tauxReussite);
                    classement.put("nombreNotes", c.getNotes().size());
                    classement.put("nombreInscrits", c.getInscriptions().size());
                    return classement;
                })
                .sorted((c1, c2) -> Double.compare((Double) c2.get("moyenne"), (Double) c1.get("moyenne")))
                .collect(Collectors.toList());
    }
    
    @Override
    public long countNotes() {
        return noteRepository.count();
    }
}