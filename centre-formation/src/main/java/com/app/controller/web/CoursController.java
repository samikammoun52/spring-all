package com.app.controller.web;

import com.app.model.dto.CoursDTO;
import com.app.model.entity.Cours;
import com.app.model.entity.Formateur;
import com.app.service.CoursService;
import com.app.service.FormateurService;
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
@RequestMapping("/admin/cours")
@PreAuthorize("hasRole('ADMIN')")
public class CoursController {
    
    @Autowired
    private CoursService coursService;
    
    @Autowired
    private FormateurService formateurService;
    
    @GetMapping
    public String listCours(Model model) {
        List<Cours> cours = coursService.getAllCours();
        List<Cours> coursOuverts = coursService.getCoursOuvertsInscription();
        List<Cours> coursSansFormateur = coursService.getCoursSansFormateur();
        List<Cours> coursPresqueComplets = coursService.getCoursPresqueComplets();
        
        model.addAttribute("cours", cours);
        model.addAttribute("coursOuverts", coursOuverts);
        model.addAttribute("coursSansFormateur", coursSansFormateur.size());
        model.addAttribute("coursPresqueComplets", coursPresqueComplets.size());
        return "admin/cours";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        CoursDTO coursDTO = new CoursDTO();
        List<Formateur> formateurs = formateurService.getAllFormateurs();
        
        model.addAttribute("coursDTO", coursDTO);
        model.addAttribute("formateurs", formateurs);
        return "admin/cours-form";
    }
    
    @PostMapping
    public String createCours(@Valid @ModelAttribute CoursDTO coursDTO,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            List<Formateur> formateurs = formateurService.getAllFormateurs();
            model.addAttribute("formateurs", formateurs);
            return "admin/cours-form";
        }
        
        try {
            coursService.createCours(coursDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Cours créé avec succès!");
            return "redirect:/admin/cours";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/cours/new";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Cours cours = coursService.getCoursById(id);
        List<Formateur> formateurs = formateurService.getAllFormateurs();
        
        CoursDTO coursDTO = new CoursDTO();
        coursDTO.setId(cours.getId());
        coursDTO.setCode(cours.getCode());
        coursDTO.setTitre(cours.getTitre());
        coursDTO.setDescription(cours.getDescription());
        coursDTO.setPlacesDisponibles(cours.getPlacesDisponibles());
        coursDTO.setDateDebut(cours.getDateDebut());
        coursDTO.setDateFin(cours.getDateFin());
        coursDTO.setEstOuvertInscription(cours.getEstOuvertInscription());
        
        if (cours.getFormateur() != null) {
            coursDTO.setFormateurId(cours.getFormateur().getId());
            coursDTO.setFormateurNom(cours.getFormateur().getNom());
        }
        
        model.addAttribute("coursDTO", coursDTO);
        model.addAttribute("formateurs", formateurs);
        model.addAttribute("nombreInscrits", cours.getNombreEtudiantsInscrits());
        return "admin/cours-form";
    }
    
    @PostMapping("/{id}")
    public String updateCours(@PathVariable Long id,
                             @Valid @ModelAttribute CoursDTO coursDTO,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            List<Formateur> formateurs = formateurService.getAllFormateurs();
            model.addAttribute("formateurs", formateurs);
            return "admin/cours-form";
        }
        
        try {
            coursService.updateCours(id, coursDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Cours mis à jour avec succès!");
            return "redirect:/admin/cours";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/cours/" + id + "/edit";
        }
    }
    
    @GetMapping("/{id}/delete")
    public String deleteCours(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            coursService.deleteCours(id);
            redirectAttributes.addFlashAttribute("successMessage", "Cours supprimé avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/cours";
    }
    
    @GetMapping("/{id}/inscriptions")
    public String viewInscriptions(@PathVariable Long id, Model model) {
        Cours cours = coursService.getCoursById(id);
        model.addAttribute("cours", cours);
        return "admin/cours-inscriptions";
    }
    
    @GetMapping("/{id}/ouvrir")
    public String ouvrirInscriptions(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            coursService.ouvrirInscriptions(id);
            redirectAttributes.addFlashAttribute("successMessage", "Inscriptions ouvertes pour ce cours!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/cours";
    }
    
    @GetMapping("/{id}/fermer")
    public String fermerInscriptions(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            coursService.fermerInscriptions(id);
            redirectAttributes.addFlashAttribute("successMessage", "Inscriptions fermées pour ce cours!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/cours";
    }
    
    @GetMapping("/search")
    public String searchCours(@RequestParam String keyword, Model model) {
        List<Cours> cours = coursService.searchCours(keyword);
        model.addAttribute("cours", cours);
        model.addAttribute("keyword", keyword);
        return "admin/cours";
    }
}