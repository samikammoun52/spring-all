package com.app.controller.web;

import com.app.model.dto.SalleDTO;
import com.app.model.entity.Salle;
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
@RequestMapping("/admin/salles")
@PreAuthorize("hasRole('ADMIN')")
public class SalleController {
    
    @Autowired
    private SalleService salleService;
    
    @GetMapping
    public String listSalles(Model model) {
        List<Salle> salles = salleService.getAllSalles();
        List<Salle> sallesDisponibles = salleService.getSallesDisponibles();
        
        model.addAttribute("salles", salles);
        model.addAttribute("sallesDisponibles", sallesDisponibles.size());
        return "admin/salles";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("salleDTO", new SalleDTO());
        return "admin/salle-form";
    }
    
    @PostMapping
    public String createSalle(@Valid @ModelAttribute SalleDTO salleDTO,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/salle-form";
        }
        
        try {
            salleService.createSalle(salleDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Salle créée avec succès!");
            return "redirect:/admin/salles";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/salles/new";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Salle salle = salleService.getSalleById(id);
        
        SalleDTO salleDTO = new SalleDTO();
        salleDTO.setId(salle.getId());
        salleDTO.setNumero(salle.getNumero());
        salleDTO.setNom(salle.getNom());
        salleDTO.setCapacite(salle.getCapacite());
        salleDTO.setEquipements(salle.getEquipements());
        salleDTO.setEstDisponible(salle.getEstDisponible());
        
        model.addAttribute("salleDTO", salleDTO);
        return "admin/salle-form";
    }
    
    @PostMapping("/{id}")
    public String updateSalle(@PathVariable Long id,
                             @Valid @ModelAttribute SalleDTO salleDTO,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/salle-form";
        }
        
        try {
            salleService.updateSalle(id, salleDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Salle mise à jour avec succès!");
            return "redirect:/admin/salles";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/salles/" + id + "/edit";
        }
    }
    
    @GetMapping("/{id}/delete")
    public String deleteSalle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            salleService.deleteSalle(id);
            redirectAttributes.addFlashAttribute("successMessage", "Salle supprimée avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/salles";
    }
    
    @GetMapping("/{id}/indisponible")
    public String rendreIndisponible(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            salleService.rendreSalleIndisponible(id);
            redirectAttributes.addFlashAttribute("successMessage", "Salle marquée comme indisponible!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/salles";
    }
    
    @GetMapping("/{id}/disponible")
    public String rendreDisponible(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            salleService.rendreSalleDisponible(id);
            redirectAttributes.addFlashAttribute("successMessage", "Salle marquée comme disponible!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/salles";
    }
    
    @GetMapping("/search")
    public String searchSalles(@RequestParam String keyword, Model model) {
        List<Salle> salles = salleService.searchSalles(keyword);
        model.addAttribute("salles", salles);
        model.addAttribute("keyword", keyword);
        return "admin/salles";
    }
    
    @GetMapping("/capacite/{capaciteMin}")
    public String getSallesByCapacite(@PathVariable Integer capaciteMin, Model model) {
        List<Salle> salles = salleService.getSallesByCapacite(capaciteMin);
        model.addAttribute("salles", salles);
        model.addAttribute("capaciteMin", capaciteMin);
        return "admin/salles";
    }
}