package com.app.controller.web;

import com.app.model.dto.InscriptionDTO;
import com.app.model.entity.Cours;
import com.app.model.entity.Etudiant;
import com.app.model.entity.Inscription;
import com.app.service.CoursService;
import com.app.service.EtudiantService;
import com.app.service.InscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/inscriptions")
@PreAuthorize("hasRole('ADMIN')")
public class InscriptionController {
    
    @Autowired
    private InscriptionService inscriptionService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private CoursService coursService;
    
    @GetMapping
    public String listInscriptions(Model model) {
        List<Inscription> inscriptions = inscriptionService.getAllInscriptions();
        List<Inscription> recentInscriptions = inscriptionService.getInscriptionsRecent();
        
        model.addAttribute("inscriptions", inscriptions);
        model.addAttribute("recentInscriptions", recentInscriptions);
        model.addAttribute("totalInscriptions", inscriptions.size());
        return "admin/inscriptions";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<Etudiant> etudiants = etudiantService.getAllEtudiants();
        List<Cours> cours = coursService.getCoursOuvertsInscription();
        
        model.addAttribute("inscriptionDTO", new InscriptionDTO());
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("cours", cours);
        return "admin/inscription-form";
    }
    
    @PostMapping
    public String createInscription(@ModelAttribute InscriptionDTO inscriptionDTO,
                                   RedirectAttributes redirectAttributes) {
        try {
            inscriptionService.inscrireEtudiant(
                inscriptionDTO.getEtudiantId(), 
                inscriptionDTO.getCoursId()
            );
            redirectAttributes.addFlashAttribute("successMessage", "Étudiant inscrit avec succès!");
            return "redirect:/admin/inscriptions";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/inscriptions/new";
        }
    }
    
    @GetMapping("/{id}/delete")
    public String deleteInscription(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            inscriptionService.desinscrireById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Inscription supprimée avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/inscriptions";
    }
    
    @GetMapping("/etudiant/{etudiantId}")
    public String getInscriptionsByEtudiant(@PathVariable Long etudiantId, Model model) {
        Etudiant etudiant = etudiantService.getEtudiantById(etudiantId);
        List<Inscription> inscriptions = inscriptionService.getInscriptionsByEtudiant(etudiantId);
        List<Cours> coursDisponibles = coursService.getCoursOuvertsInscription();
        
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("inscriptions", inscriptions);
        model.addAttribute("coursDisponibles", coursDisponibles);
        return "admin/etudiant-inscriptions";
    }
    
    @GetMapping("/cours/{coursId}")
    public String getInscriptionsByCours(@PathVariable Long coursId, Model model) {
        Cours cours = coursService.getCoursById(coursId);
        List<Inscription> inscriptions = inscriptionService.getInscriptionsByCours(coursId);
        List<Etudiant> etudiants = etudiantService.getAllEtudiants();
        
        model.addAttribute("cours", cours);
        model.addAttribute("inscriptions", inscriptions);
        model.addAttribute("etudiants", etudiants);
        return "admin/cours-inscriptions";
    }
    
    @GetMapping("/inscrire/{etudiantId}/{coursId}")
    public String inscrireEtudiant(@PathVariable Long etudiantId,
                                  @PathVariable Long coursId,
                                  RedirectAttributes redirectAttributes) {
        try {
            inscriptionService.inscrireEtudiant(etudiantId, coursId);
            redirectAttributes.addFlashAttribute("successMessage", "Étudiant inscrit avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/inscriptions/cours/" + coursId;
    }
    
    @GetMapping("/desinscrire/{etudiantId}/{coursId}")
    public String desinscrireEtudiant(@PathVariable Long etudiantId,
                                     @PathVariable Long coursId,
                                     RedirectAttributes redirectAttributes) {
        try {
            inscriptionService.desinscrireEtudiant(etudiantId, coursId);
            redirectAttributes.addFlashAttribute("successMessage", "Étudiant désinscrit avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/inscriptions/cours/" + coursId;
    }
    
    @GetMapping("/search")
    public String searchInscriptions(@RequestParam String keyword, Model model) {
        List<Inscription> inscriptions = inscriptionService.rechercherInscriptions(keyword);
        model.addAttribute("inscriptions", inscriptions);
        model.addAttribute("keyword", keyword);
        return "admin/inscriptions";
    }
}
