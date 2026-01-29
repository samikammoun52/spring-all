package com.app.controller.web;

import com.app.model.dto.EmploiDuTempsDTO;
import com.app.model.dto.SeanceCoursDTO;
import com.app.model.entity.*;
import com.app.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
 

@Controller
@RequestMapping("/admin/planning")
@PreAuthorize("hasRole('ADMIN')")
public class PlanningController {
    
    @Autowired
    private PlanningService planningService;
    
    @Autowired
    private SalleService salleService;
    
    @Autowired
    private CoursService coursService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private FormateurService formateurService;
    
    @GetMapping
    public String listSeances(Model model) {
        List<SeanceCours> seances = planningService.getAllSeances();
        List<SeanceCours> seancesFutures = planningService.getSeancesFutures();
        List<SeanceCours> seancesEnCours = planningService.getSeancesEnCours();
        List<SeanceCours> seancesNonConfirmees = planningService.getSeancesNonConfirmees();
        
        model.addAttribute("seances", seances);
        model.addAttribute("seancesFutures", seancesFutures);
        model.addAttribute("seancesEnCours", seancesEnCours.size());
        model.addAttribute("seancesNonConfirmees", seancesNonConfirmees.size());
        model.addAttribute("aujourdhui", LocalDate.now());
        return "admin/planning";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        List<Cours> cours = coursService.getAllCours();
        List<Salle> salles = salleService.getSallesDisponibles();
        
        model.addAttribute("seanceDTO", new SeanceCoursDTO());
        model.addAttribute("cours", cours);
        model.addAttribute("salles", salles);
        model.addAttribute("aujourdhui", LocalDate.now());
        model.addAttribute("heures", getHeuresDisponibles());
        return "admin/seance-form";
    }
    
    @PostMapping
    public String createSeance(@Valid @ModelAttribute SeanceCoursDTO seanceDTO,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            List<Cours> cours = coursService.getAllCours();
            List<Salle> salles = salleService.getSallesDisponibles();
            
            model.addAttribute("cours", cours);
            model.addAttribute("salles", salles);
            model.addAttribute("aujourdhui", LocalDate.now());
            model.addAttribute("heures", getHeuresDisponibles());
            return "admin/seance-form";
        }
        
        try {
            planningService.planifierSeance(seanceDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Séance planifiée avec succès!");
            return "redirect:/admin/planning";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/planning/new";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        SeanceCours seance = planningService.getSeanceById(id);
        List<Cours> cours = coursService.getAllCours();
        List<Salle> salles = salleService.getAllSalles();
        
        SeanceCoursDTO seanceDTO = new SeanceCoursDTO();
        seanceDTO.setId(seance.getId());
        seanceDTO.setCoursId(seance.getCours().getId());
        seanceDTO.setSalleId(seance.getSalle().getId());
        seanceDTO.setDateSeance(seance.getDateSeance());
        seanceDTO.setHeureDebut(seance.getHeureDebut());
        seanceDTO.setHeureFin(seance.getHeureFin());
        seanceDTO.setTypeSeance(seance.getTypeSeance());
        seanceDTO.setDescription(seance.getDescription());
        seanceDTO.setEstConfirme(seance.getEstConfirme());
        
        model.addAttribute("seanceDTO", seanceDTO);
        model.addAttribute("cours", cours);
        model.addAttribute("salles", salles);
        model.addAttribute("aujourdhui", LocalDate.now());
        model.addAttribute("heures", getHeuresDisponibles());
        return "admin/seance-form";
    }
    
    @PostMapping("/{id}")
    public String updateSeance(@PathVariable Long id,
                              @Valid @ModelAttribute SeanceCoursDTO seanceDTO,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            List<Cours> cours = coursService.getAllCours();
            List<Salle> salles = salleService.getAllSalles();
            
            model.addAttribute("cours", cours);
            model.addAttribute("salles", salles);
            model.addAttribute("aujourdhui", LocalDate.now());
            model.addAttribute("heures", getHeuresDisponibles());
            return "admin/seance-form";
        }
        
        try {
            planningService.mettreAJourSeance(id, seanceDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Séance mise à jour avec succès!");
            return "redirect:/admin/planning";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/planning/" + id + "/edit";
        }
    }
    
    @GetMapping("/{id}/delete")
    public String deleteSeance(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            planningService.annulerSeance(id);
            redirectAttributes.addFlashAttribute("successMessage", "Séance annulée avec succès!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/planning";
    }
    
    @GetMapping("/{id}/confirmer")
    public String confirmerSeance(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            planningService.confirmerSeance(id);
            redirectAttributes.addFlashAttribute("successMessage", "Séance confirmée!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/planning";
    }
    
    @GetMapping("/salle/{salleId}")
    public String getSeancesBySalle(@PathVariable Long salleId, Model model) {
        Salle salle = salleService.getSalleById(salleId);
        List<SeanceCours> seances = planningService.getSeancesBySalle(salleId);
        
        model.addAttribute("salle", salle);
        model.addAttribute("seances", seances);
        return "admin/salle-planning";
    }
    
    @GetMapping("/cours/{coursId}")
    public String getSeancesByCours(@PathVariable Long coursId, Model model) {
        Cours cours = coursService.getCoursById(coursId);
        List<SeanceCours> seances = planningService.getSeancesByCours(coursId);
        
        model.addAttribute("cours", cours);
        model.addAttribute("seances", seances);
        return "admin/cours-planning";
    }
    
    @GetMapping("/etudiant/{etudiantId}")
    public String getEmploiDuTempsEtudiant(@PathVariable Long etudiantId,
                                          @RequestParam(required = false) 
                                          @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate debut,
                                          @RequestParam(required = false)
                                          @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fin,
                                          Model model) {
        Etudiant etudiant = etudiantService.getEtudiantById(etudiantId);
        
        if (debut == null) {
            debut = LocalDate.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        }
        if (fin == null) {
            fin = debut.plusDays(6);
        }
        
        EmploiDuTempsDTO emploiDuTemps = planningService.getEmploiDuTempsEtudiant(etudiantId, debut, fin);
        
        LocalDate today = LocalDate.now();
        LocalDate mondayThisWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDate mondayNextWeek = today.plusWeeks(1).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("emploiDuTemps", emploiDuTemps);
        model.addAttribute("debut", debut);
        model.addAttribute("fin", fin);
        model.addAttribute("today", today);
        model.addAttribute("mondayThisWeek", mondayThisWeek);
        model.addAttribute("mondayNextWeek", mondayNextWeek);
        return "admin/etudiant-emploi-du-temps";
    }
    
    @GetMapping("/formateur/{formateurId}")
    public String getEmploiDuTempsFormateur(@PathVariable Long formateurId,
                                           @RequestParam(required = false)
                                           @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate debut,
                                           @RequestParam(required = false)
                                           @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fin,
                                           Model model) {
        Formateur formateur = formateurService.getFormateurById(formateurId);
        
        if (debut == null) {
            debut = LocalDate.now();
        }
        if (fin == null) {
            fin = debut.plusDays(7);
        }
        
        EmploiDuTempsDTO emploiDuTemps = planningService.getEmploiDuTempsFormateur(formateurId, debut, fin);
        
        LocalDate today = LocalDate.now();
        LocalDate mondayThisWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDate mondayNextWeek = today.plusWeeks(1).with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        
        model.addAttribute("formateur", formateur);
        model.addAttribute("emploiDuTemps", emploiDuTemps);
        model.addAttribute("debut", debut);
        model.addAttribute("fin", fin);
        model.addAttribute("today", today);
        model.addAttribute("mondayThisWeek", mondayThisWeek);
        model.addAttribute("mondayNextWeek", mondayNextWeek);
        return "admin/formateur-emploi-du-temps";
    }
    /*
    @GetMapping("/jour/{date}")
    public String getSeancesDuJour(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
                                  Model model) {
        List<SeanceCours> seances = planningService.getSeancesByDate(date);
        
        model.addAttribute("date", date);
        model.addAttribute("seances", seances);
        model.addAttribute("jourSemaine", date.getDayOfWeek().getDisplayName(
            java.time.format.TextStyle.FULL, java.util.Locale.FRENCH));
        return "admin/jour-planning";
    }
    
    @GetMapping("/periode")
    public String getSeancesParPeriode(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate debut,
                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fin,
                                      Model model) {
        List<SeanceCours> seances = planningService.getSeancesByPeriode(debut, fin);
        Map<String, Object> stats = planningService.getStatistiquesPlanning(debut, fin);
        
        model.addAttribute("seances", seances);
        model.addAttribute("stats", stats);
        model.addAttribute("debut", debut);
        model.addAttribute("fin", fin);
        return "admin/planning-periode";
    }
    */
    @GetMapping("/verifier-conflits")
    public String verifierConflits(@RequestParam Long coursId,
                                  @RequestParam Long salleId,
                                  @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
                                  @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime heureDebut,
                                  @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime heureFin,
                                  Model model) {
        SeanceCoursDTO seanceDTO = new SeanceCoursDTO();
        seanceDTO.setCoursId(coursId);
        seanceDTO.setSalleId(salleId);
        seanceDTO.setDateSeance(date);
        seanceDTO.setHeureDebut(heureDebut);
        seanceDTO.setHeureFin(heureFin);
        
        List<SeanceCours> conflits = planningService.verifierConflits(seanceDTO);
        
        model.addAttribute("conflits", conflits);
        model.addAttribute("seanceDTO", seanceDTO);
        return "admin/conflits";
    }
    
    private List<LocalTime> getHeuresDisponibles() {
        List<LocalTime> heures = new ArrayList<>();
        for (int h = 8; h <= 20; h++) {
            for (int m = 0; m < 60; m += 30) {
                heures.add(LocalTime.of(h, m));
            }
        }
        return heures;
    }
}
