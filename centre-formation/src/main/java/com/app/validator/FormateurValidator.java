package com.app.validator;

import com.app.model.dto.FormateurDTO;
import com.app.model.entity.Formateur;
import com.app.service.FormateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
public class FormateurValidator implements Validator {
    
    @Autowired
    private FormateurService formateurService;
    
    @Override
    public boolean supports(Class<?> clazz) {
        return FormateurDTO.class.equals(clazz);
    }
    
    @Override
    public void validate(Object target, Errors errors) {
        FormateurDTO formateurDTO = (FormateurDTO) target;
        
        // Validation personnalisée pour le mot de passe
        if (formateurDTO.getId() == null && 
            (formateurDTO.getMotDePasse() == null || formateurDTO.getMotDePasse().length() < 6)) {
            errors.rejectValue("motDePasse", "password.size", 
                    "Le mot de passe doit contenir au moins 6 caractères");
        }
        
        // Validation de l'email unique
        if (formateurService.existsByEmail(formateurDTO.getEmail())) {
            // Vérifier si c'est une mise à jour du même formateur
            try {
                if (formateurDTO.getId() != null) {
                    Formateur existing = formateurService.getFormateurById(formateurDTO.getId());
                    if (!existing.getEmail().equals(formateurDTO.getEmail())) {
                        errors.rejectValue("email", "email.unique", 
                                "Cet email est déjà utilisé par un autre formateur");
                    }
                } else {
                    errors.rejectValue("email", "email.unique", 
                            "Cet email est déjà utilisé par un autre formateur");
                }
            } catch (RuntimeException e) {
                // L'ID n'existe pas, donc nouvelle création
                errors.rejectValue("email", "email.unique", 
                        "Cet email est déjà utilisé par un autre formateur");
            }
        }
    }
}