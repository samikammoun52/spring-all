package com.app.controller.web;


import com.app.model.dto.EtudiantDTO;
import com.app.model.dto.StatistiqueDTO;
import com.app.model.entity.Cours;
import com.app.model.entity.Etudiant;
import com.app.model.entity.Inscription;
import com.app.model.entity.SeanceCours;
import com.app.service.CoursService;
import com.app.service.EtudiantService;
import com.app.service.FormateurService;
import com.app.service.InscriptionService;
import com.app.service.NoteService;
import com.app.service.PlanningService;
import com.app.service.SalleService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private FormateurService formateurService;
    
    @Autowired
    private CoursService coursService;
    
    @Autowired
    private InscriptionService inscriptionService;
    
    @Autowired
    private NoteService noteService;
    
    @Autowired
    private SalleService salleService;
    
    @Autowired
    private PlanningService planningService;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalEtudiants = etudiantService.countEtudiants();
        long totalFormateurs = formateurService.countFormateurs();
        long totalCours = coursService.countCours();
        long totalInscriptions = inscriptionService.getAllInscriptions().size();
        long totalNotes = noteService.countNotes();
		long totalSeances = planningService.countSeances();
        long totalSalles = salleService.getAllSalles().size();
        
        StatistiqueDTO statsNotes = noteService.getStatistiquesGenerales();
        List<Cours> coursOuverts = coursService.getCoursOuvertsInscription();
        List<Cours> coursPresqueComplets = coursService.getCoursPresqueComplets();
        List<Inscription> inscriptionsRecentes = inscriptionService.getInscriptionsRecent();
        List<SeanceCours> seancesEnCours = planningService.getSeancesEnCours();
        List<SeanceCours> seancesFutures = planningService.getSeancesFutures();
        
        model.addAttribute("totalEtudiants", totalEtudiants);
        model.addAttribute("totalFormateurs", totalFormateurs);
        model.addAttribute("totalCours", totalCours);
        model.addAttribute("totalInscriptions", totalInscriptions);
        model.addAttribute("totalNotes", totalNotes);
        model.addAttribute("totalSeances", totalSeances);
        model.addAttribute("totalSalles", totalSalles);
        model.addAttribute("coursOuverts", coursOuverts.size());
        model.addAttribute("coursPresqueComplets", coursPresqueComplets.size());
        model.addAttribute("inscriptionsRecentes", inscriptionsRecentes);
        model.addAttribute("seancesEnCours", seancesEnCours.size());
        model.addAttribute("seancesFutures", seancesFutures.size());
        model.addAttribute("statsNotes", statsNotes);
        
        return "admin/dashboard";
    }
    
    @GetMapping("/etudiants")
    public String listEtudiants(Model model) {
        List<Etudiant> etudiants = etudiantService.getAllEtudiants();
        model.addAttribute("etudiants", etudiants);
        return "admin/etudiants";
    }
    
    @GetMapping("/etudiants/new")
    public String showCreateForm(Model model) {
        model.addAttribute("etudiantDTO", new EtudiantDTO());
        return "admin/etudiant-form";
    }
    
    @PostMapping("/etudiants")
    public String createEtudiant(@Valid @ModelAttribute EtudiantDTO etudiantDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/etudiant-form";
        }
        
        try {
            etudiantService.createEtudiant(etudiantDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Étudiant créé avec succès!");
            return "redirect:/admin/etudiants";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/etudiants/new";
        }
    }
    
    @GetMapping("/etudiants/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Etudiant etudiant = etudiantService.getEtudiantById(id);
        EtudiantDTO etudiantDTO = new EtudiantDTO();
        etudiantDTO.setId(etudiant.getId());
        etudiantDTO.setMatricule(etudiant.getMatricule());
        etudiantDTO.setNom(etudiant.getNom());
        etudiantDTO.setPrenom(etudiant.getPrenom());
        etudiantDTO.setEmail(etudiant.getEmail());
        etudiantDTO.setDateInscription(etudiant.getDateInscription());
        
        model.addAttribute("etudiantDTO", etudiantDTO);
        return "admin/etudiant-form";
    }
    
    @PostMapping("/etudiants/{id}")
    public String updateEtudiant(@PathVariable Long id,
                                 @Valid @ModelAttribute EtudiantDTO etudiantDTO,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/etudiant-form";
        }
        
        try {
            etudiantService.updateEtudiant(id, etudiantDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Étudiant mis à jour avec succès!");
            return "redirect:/admin/etudiants";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/etudiants/" + id + "/edit";
        }
    }
    
    @GetMapping("/etudiants/{id}/delete")
    public String deleteEtudiant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            etudiantService.deleteEtudiant(id);
            redirectAttributes.addFlashAttribute("successMessage", "Étudiant supprimé avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/etudiants";
    }
    
    @GetMapping("/etudiants/search")
    public String searchEtudiants(@RequestParam String keyword, Model model) {
        List<Etudiant> etudiants = etudiantService.searchEtudiants(keyword);
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("keyword", keyword);
        return "admin/etudiants";
    }
}