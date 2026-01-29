package com.app.controller.web;

import com.app.model.dto.FormateurDTO;
import com.app.model.entity.Formateur;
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
@RequestMapping("/admin/formateurs")
@PreAuthorize("hasRole('ADMIN')")
public class FormateurController {
    
    @Autowired
    private FormateurService formateurService;
    
    @GetMapping
    public String listFormateurs(@RequestParam(required = false) String specialite,
            @RequestParam(required = false) String keyword,
            Model model) {
		List<Formateur> formateurs;
		
		if (keyword != null && !keyword.isEmpty()) {
			formateurs = formateurService.searchFormateurs(keyword);
			model.addAttribute("keyword", keyword);
		} else if (specialite != null && !specialite.isEmpty()) {
			formateurs = formateurService.findBySpecialite(specialite);
			model.addAttribute("selectedSpecialite", specialite);
		} else {
			formateurs = formateurService.getAllFormateurs();
		}
        List<String> specialites = ((com.app.service.implementation.FormateurServiceImpl) formateurService).getAllSpecialites();
        
        model.addAttribute("formateurs", formateurs);
        model.addAttribute("specialites", specialites);
        return "admin/formateurs";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("formateurDTO", new FormateurDTO());
        return "admin/formateur-form";
    }
    
    @PostMapping
    public String createFormateur(@Valid @ModelAttribute FormateurDTO formateurDTO,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/formateur-form";
        }
        
        try {
            formateurService.createFormateur(formateurDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Formateur créé avec succès!");
            return "redirect:/admin/formateurs";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/formateurs/new";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Formateur formateur = formateurService.getFormateurById(id);
        FormateurDTO formateurDTO = new FormateurDTO();
        formateurDTO.setId(formateur.getId());
        formateurDTO.setNom(formateur.getNom());
        formateurDTO.setPrenom(formateur.getPrenom());
        formateurDTO.setSpecialite(formateur.getSpecialite());
        formateurDTO.setEmail(formateur.getEmail());
        
        model.addAttribute("formateurDTO", formateurDTO);
        return "admin/formateur-form";
    }
    
    @PostMapping("/{id}")
    public String updateFormateur(@PathVariable Long id,
                                  @Valid @ModelAttribute FormateurDTO formateurDTO,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/formateur-form";
        }
        
        try {
            formateurService.updateFormateur(id, formateurDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Formateur mis à jour avec succès!");
            return "redirect:/admin/formateurs";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/formateurs/" + id + "/edit";
        }
    }
    
    @GetMapping("/{id}/delete")
    public String deleteFormateur(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            formateurService.deleteFormateur(id);
            redirectAttributes.addFlashAttribute("successMessage", "Formateur supprimé avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/formateurs";
    }
    
    @GetMapping("/search")
    public String searchFormateurs(@RequestParam String keyword, Model model) {
        List<Formateur> formateurs = formateurService.searchFormateurs(keyword);
        List<String> specialites = ((com.app.service.implementation.FormateurServiceImpl) formateurService).getAllSpecialites();
        
        model.addAttribute("formateurs", formateurs);
        model.addAttribute("specialites", specialites);
        model.addAttribute("keyword", keyword);
        return "admin/formateurs";
    }
    
    @GetMapping("/{id}/cours")
    public String viewFormateurCours(@PathVariable Long id, Model model) {
        Formateur formateur = formateurService.getFormateurByIdWithCours(id);
        model.addAttribute("formateur", formateur);
        model.addAttribute("cours", formateur.getCours());
        return "admin/formateur-cours";
    }
}