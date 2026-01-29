package com.app.controller.web;

import com.app.model.dto.NoteDTO;
import com.app.model.dto.StatistiqueDTO;
import com.app.model.entity.Cours;
import com.app.model.entity.Etudiant;
import com.app.model.entity.Note;
import com.app.service.CoursService;
import com.app.service.EtudiantService;
import com.app.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/notes")
@PreAuthorize("hasRole('ADMIN')")
public class NoteController {
    
    @Autowired
    private NoteService noteService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private CoursService coursService;
    
    @GetMapping
    public String listNotes(Model model) {
        List<Note> notes = noteService.getAllNotes();
        StatistiqueDTO stats = noteService.getStatistiquesGenerales();
        
        model.addAttribute("notes", notes);
        model.addAttribute("stats", stats);
        return "admin/notes";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<Etudiant> etudiants = etudiantService.getAllEtudiants();
        List<Cours> cours = coursService.getAllCours();
        
        model.addAttribute("noteDTO", new NoteDTO());
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("cours", cours);
        return "admin/note-form";
    }
    
    @PostMapping
    public String createNote(@Valid @ModelAttribute NoteDTO noteDTO,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            List<Etudiant> etudiants = etudiantService.getAllEtudiants();
            List<Cours> cours = coursService.getAllCours();
            
            model.addAttribute("etudiants", etudiants);
            model.addAttribute("cours", cours);
            return "admin/note-form";
        }
        
        try {
            noteService.attribuerNote(noteDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Note attribuée avec succès!");
            return "redirect:/admin/notes";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/notes/new";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Note note = noteService.getNoteById(id);
        List<Etudiant> etudiants = etudiantService.getAllEtudiants();
        List<Cours> cours = coursService.getAllCours();
        
        NoteDTO noteDTO = new NoteDTO();
        noteDTO.setId(note.getId());
        noteDTO.setValeur(note.getValeur());
        noteDTO.setEtudiantId(note.getEtudiant().getId());
        noteDTO.setCoursId(note.getCours().getId());
        
        model.addAttribute("noteDTO", noteDTO);
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("cours", cours);
        model.addAttribute("etudiantNom", note.getEtudiant().getFullName());
        model.addAttribute("coursTitre", note.getCours().getTitre());
        return "admin/note-form";
    }
    
    @PostMapping("/{id}")
    public String updateNote(@PathVariable Long id,
                            @Valid @ModelAttribute NoteDTO noteDTO,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            List<Etudiant> etudiants = etudiantService.getAllEtudiants();
            List<Cours> cours = coursService.getAllCours();
            
            model.addAttribute("etudiants", etudiants);
            model.addAttribute("cours", cours);
            return "admin/note-form";
        }
        
        try {
            noteService.mettreAJourNote(id, noteDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Note mise à jour avec succès!");
            return "redirect:/admin/notes";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/notes/" + id + "/edit";
        }
    }
    
    @GetMapping("/{id}/delete")
    public String deleteNote(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            noteService.supprimerNote(id);
            redirectAttributes.addFlashAttribute("successMessage", "Note supprimée avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/notes";
    }
    
    @GetMapping("/cours/{coursId}")
    public String getNotesByCours(@PathVariable Long coursId, Model model) {
        Cours cours = coursService.getCoursById(coursId);
        List<Note> notes = noteService.getNotesByCours(coursId);
        Map<String, Object> stats = noteService.getStatistiquesCours(coursId);
        
        model.addAttribute("cours", cours);
        model.addAttribute("notes", notes);
        model.addAttribute("stats", stats);
        return "admin/cours-notes";
    }
    
    @GetMapping("/etudiant/{etudiantId}")
    public String getNotesByEtudiant(@PathVariable Long etudiantId, Model model) {
        Etudiant etudiant = etudiantService.getEtudiantById(etudiantId);
        List<Note> notes = noteService.getNotesByEtudiant(etudiantId);
        Map<String, Object> stats = noteService.getStatistiquesEtudiant(etudiantId);
        
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("notes", notes);
        model.addAttribute("stats", stats);
        return "admin/etudiant-notes";
    }
    
    @GetMapping("/bulk/{coursId}")
    public String showBulkForm(@PathVariable Long coursId, Model model) {
        Cours cours = coursService.getCoursById(coursId);
        List<Etudiant> etudiantsInscrits = cours.getInscriptions().stream()
                .map(inscription -> inscription.getEtudiant())
                .toList();
        Map<Long, Double> notesExistantes = new HashMap<>();
        List<Note> notes = noteService.getNotesByCours(cours.getId());
        for (Note note : notes) {
            notesExistantes.put(note.getEtudiant().getId(), note.getValeur());
        }
        model.addAttribute("cours", cours);
        model.addAttribute("notesExistantes", notesExistantes);
        model.addAttribute("etudiants", etudiantsInscrits);
        return "admin/note-bulk-form";
    }
    
    @PostMapping("/bulk/{coursId}")
    public String saveBulkNotes(@PathVariable Long coursId,
                               @RequestParam Map<String, String> allParams,
                               RedirectAttributes redirectAttributes) {
        try {
            int notesAjoutees = 0;
            
            for (Map.Entry<String, String> entry : allParams.entrySet()) {
                if (entry.getKey().startsWith("note_")) {
                    Long etudiantId = Long.parseLong(entry.getKey().substring(5));
                    String noteValue = entry.getValue();
                    
                    if (noteValue != null && !noteValue.trim().isEmpty()) {
                        double valeur = Double.parseDouble(noteValue);
                        
                        NoteDTO noteDTO = new NoteDTO();
                        noteDTO.setEtudiantId(etudiantId);
                        noteDTO.setCoursId(coursId);
                        noteDTO.setValeur(valeur);
                        
                        // Vérifier si une note existe déjà
                       // if (!noteService.existeNotePourEtudiantCours(etudiantId, coursId)) {
                            noteService.attribuerNote(noteDTO);
                            notesAjoutees++;
                       // }
                    }
                }
            }
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    notesAjoutees + " notes attribuées avec succès!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Erreur lors de l'attribution des notes: " + e.getMessage());
        }
        
        return "redirect:/admin/notes/cours/" + coursId;
    }
    
    @GetMapping("/statistiques")
    public String showStatistiques(Model model) {
        StatistiqueDTO stats = noteService.getStatistiquesGenerales();
        List<Map<String, Object>> classementEtudiants = noteService.getClassementEtudiants();
        List<Map<String, Object>> classementCours = noteService.getClassementCours();
        
        model.addAttribute("stats", stats);
        model.addAttribute("classementEtudiants", classementEtudiants);
        model.addAttribute("classementCours", classementCours);
        return "admin/statistiques";
    }
}