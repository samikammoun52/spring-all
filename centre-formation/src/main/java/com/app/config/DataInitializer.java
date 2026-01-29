package com.app.config;

import com.app.model.entity.Etudiant;
import com.app.model.entity.Admin;
import com.app.model.entity.Formateur;
import com.app.model.entity.Inscription;
import com.app.model.entity.Note;
import com.app.model.entity.Salle;
import com.app.model.entity.SeanceCours;
import com.app.model.entity.Cours;
import com.app.model.enumeration.Role;  // Make sure to import Role
import com.app.repository.EtudiantRepository;
import com.app.repository.AdminRepository;
import com.app.repository.FormateurRepository;
import com.app.repository.InscriptionRepository;
import com.app.repository.NoteRepository;
import com.app.repository.SalleRepository;
import com.app.repository.SeanceCoursRepository;
import com.app.repository.CoursRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private FormateurRepository formateurRepository;
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Autowired
    private InscriptionRepository inscriptionRepository;
    
    @Autowired
    private NoteRepository noteRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private SeanceCoursRepository seanceCoursRepository;
    
    @Autowired
    private SalleRepository salleRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Vérifier si des données existent déjà
        try {
            if (etudiantRepository.count() == 0) {
                createInitialData();
            } else {
                System.out.println("=== EXISTING USERS ===");
                etudiantRepository.findAll().forEach(e -> {
                    try {
                        System.out.println("Matricule: " + e.getMatricule() + 
                                         ", Email: " + e.getEmail() + 
                                         ", Role: " + e.getRole());
                    } catch (Exception ex) {
                        System.out.println("User record present but failed to read fields: " + ex.getMessage());
                    }
                });
            }
        } catch (Exception ex) {
            // If schema isn't ready (H2 in-memory or ordering issues), attempt to create initial data anyway.
            System.out.println("Warning: couldn't read user repository count (" + ex.getMessage() + "). Proceeding to create initial data.");
            createInitialData();
        }
    }
    
    private void createInitialData() {
        System.out.println("Creating initial data...");
        
        // Créer un administrateur
        Admin admin = new Admin();
        admin.setNom("Administrateur");
        admin.setPrenom("System");
        admin.setEmail("admin@centre.fr");
        admin.setMotDePasse(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);  // Set role to ADMIN
        
        // Créer des étudiants
        Etudiant etudiant1 = new Etudiant();
        etudiant1.setMatricule("ET001");
        etudiant1.setNom("Dupont");
        etudiant1.setPrenom("Jean");
        etudiant1.setEmail("jean.dupont@email.com");
        etudiant1.setDateInscription(LocalDate.now().minusMonths(3));
        etudiant1.setMotDePasse(passwordEncoder.encode("etudiant123"));
        etudiant1.setRole(Role.ETUDIANT);  // Default is ETUDIANT, but explicit is good
        
        Etudiant etudiant2 = new Etudiant();
        etudiant2.setMatricule("ET002");
        etudiant2.setNom("Martin");
        etudiant2.setPrenom("Sophie");
        etudiant2.setEmail("sophie.martin@email.com");
        etudiant2.setDateInscription(LocalDate.now().minusMonths(2));
        etudiant2.setMotDePasse(passwordEncoder.encode("etudiant123"));
        
        Etudiant etudiant3 = new Etudiant();
        etudiant3.setMatricule("ET003");
        etudiant3.setNom("Dubois");
        etudiant3.setPrenom("Pierre");
        etudiant3.setEmail("pierre.dubois@email.com");
        etudiant3.setDateInscription(LocalDate.now().minusMonths(1));
        etudiant3.setMotDePasse(passwordEncoder.encode("etudiant123"));
        
        // Save admin first, then students
        adminRepository.save(admin);
        etudiantRepository.saveAll(Arrays.asList(etudiant1, etudiant2, etudiant3));
        
        // Créer des formateurs
        Formateur formateur1 = new Formateur();
        formateur1.setNom("Durand");
        formateur1.setSpecialite("Informatique");
        formateur1.setEmail("alain.durand@centre.fr");
        formateur1.setMotDePasse(passwordEncoder.encode("formateur123"));
        
        Formateur formateur2 = new Formateur();
        formateur2.setNom("Lefebvre");
        formateur2.setSpecialite("Réseaux");
        formateur2.setEmail("marie.lefebvre@centre.fr");
        formateur2.setMotDePasse(passwordEncoder.encode("formateur123"));
        
        formateurRepository.saveAll(Arrays.asList(formateur1, formateur2));
        
        // Créer des cours
        Cours cours1 = new Cours();
        cours1.setCode("INF101");
        cours1.setTitre("Introduction à la programmation");
        cours1.setDescription("Cours d'introduction à la programmation avec Java");
        cours1.setFormateur(formateur1);
        
        Cours cours2 = new Cours();
        cours2.setCode("INF102");
        cours2.setTitre("Bases de données");
        cours2.setDescription("Introduction aux bases de données relationnelles");
        cours2.setFormateur(formateur1);
        
        Cours cours3 = new Cours();
        cours3.setCode("RES201");
        cours3.setTitre("Réseaux informatiques");
        cours3.setDescription("Fondamentaux des réseaux TCP/IP");
        cours3.setFormateur(formateur2);
        
        coursRepository.saveAll(Arrays.asList(cours1, cours2, cours3));
        
        
     // Ajouter dans la méthode createInitialData() de DataInitializer.java
     // Après avoir créé les cours et les étudiants

     // Créer des inscriptions
     Inscription inscription1 = new Inscription();
     inscription1.setEtudiant(etudiant1);
     inscription1.setCours(cours1);
     inscription1.setDateInscription(LocalDateTime.now().minusDays(10));

     Inscription inscription2 = new Inscription();
     inscription2.setEtudiant(etudiant2);
     inscription2.setCours(cours1);
     inscription2.setDateInscription(LocalDateTime.now().minusDays(8));

     Inscription inscription3 = new Inscription();
     inscription3.setEtudiant(etudiant3);
     inscription3.setCours(cours2);
     inscription3.setDateInscription(LocalDateTime.now().minusDays(5));

     Inscription inscription4 = new Inscription();
     inscription4.setEtudiant(etudiant1);
     inscription4.setCours(cours3);
     inscription4.setDateInscription(LocalDateTime.now().minusDays(3));

     inscriptionRepository.saveAll(Arrays.asList(inscription1, inscription2, inscription3, inscription4));

     // Mettre à jour les places disponibles
     cours1.setPlacesDisponibles(cours1.getPlacesDisponibles() - 2);
     cours2.setPlacesDisponibles(cours2.getPlacesDisponibles() - 1);
     cours3.setPlacesDisponibles(cours3.getPlacesDisponibles() - 1);
     coursRepository.saveAll(Arrays.asList(cours1, cours2, cours3));

     System.out.println("Inscriptions créées: " + inscriptionRepository.count());
        
     
  // Ajouter dans la méthode createInitialData() de DataInitializer.java
  // Après avoir créé les inscriptions

  // Créer des notes
  Note note1 = new Note();
  note1.setValeur(15.5);
  note1.setEtudiant(etudiant1);
  note1.setCours(cours1);
  note1.setDateAttribution(LocalDate.now().minusDays(5));

  Note note2 = new Note();
  note2.setValeur(12.0);
  note2.setEtudiant(etudiant2);
  note2.setCours(cours1);
  note2.setDateAttribution(LocalDate.now().minusDays(4));

  Note note3 = new Note();
  note3.setValeur(8.5);
  note3.setEtudiant(etudiant3);
  note3.setCours(cours2);
  note3.setDateAttribution(LocalDate.now().minusDays(3));

  Note note4 = new Note();
  note4.setValeur(17.0);
  note4.setEtudiant(etudiant1);
  note4.setCours(cours3);
  note4.setDateAttribution(LocalDate.now().minusDays(2));

  noteRepository.saveAll(Arrays.asList(note1, note2, note3, note4));

//Ajouter dans la méthode createInitialData() de DataInitializer.java
//Après avoir créé les notes

	//Créer des salles
	Salle salle1 = new Salle();
	salle1.setNumero("A101");
	salle1.setNom("Amphithéâtre 101");
	salle1.setCapacite(100);
	salle1.setEquipements("Video projecteur, Tableau blanc, Sonorisation");
	salle1.setEstDisponible(true);
	
	Salle salle2 = new Salle();
	salle2.setNumero("B201");
	salle2.setNom("Salle TP Informatique");
	salle2.setCapacite(30);
	salle2.setEquipements("Ordinateurs, Video projecteur, Tableau blanc");
	salle2.setEstDisponible(true);
	
	Salle salle3 = new Salle();
	salle3.setNumero("C301");
	salle3.setNom("Salle de réunion");
	salle3.setCapacite(20);
	salle3.setEquipements("Tableau blanc, Vidéoconférence");
	salle3.setEstDisponible(true);
	
	salleRepository.saveAll(Arrays.asList(salle1, salle2, salle3));
	
	//Créer des séances de cours
	SeanceCours seance1 = new SeanceCours();
	seance1.setCours(cours1);
	seance1.setSalle(salle1);
	seance1.setDateSeance(LocalDate.now().plusDays(1));
	seance1.setHeureDebut(LocalTime.of(9, 0));
	seance1.setHeureFin(LocalTime.of(12, 0));
	seance1.setTypeSeance("Cours magistral");
	seance1.setDescription("Introduction à la programmation Java");
	seance1.setEstConfirme(true);
	
	SeanceCours seance2 = new SeanceCours();
	seance2.setCours(cours2);
	seance2.setSalle(salle2);
	seance2.setDateSeance(LocalDate.now().plusDays(2));
	seance2.setHeureDebut(LocalTime.of(14, 0));
	seance2.setHeureFin(LocalTime.of(17, 0));
	seance2.setTypeSeance("TP");
	seance2.setDescription("TP Bases de données");
	seance2.setEstConfirme(true);
	
	SeanceCours seance3 = new SeanceCours();
	seance3.setCours(cours3);
	seance3.setSalle(salle1);
	seance3.setDateSeance(LocalDate.now().plusDays(3));
	seance3.setHeureDebut(LocalTime.of(10, 0));
	seance3.setHeureFin(LocalTime.of(13, 0));
	seance3.setTypeSeance("Cours magistral");
	seance3.setDescription("Introduction aux réseaux TCP/IP");
	seance3.setEstConfirme(false);
	
	seanceCoursRepository.saveAll(Arrays.asList(seance1, seance2, seance3));
	
	System.out.println("Salles créées: " + salleRepository.count());
	System.out.println("Séances créées: " + seanceCoursRepository.count());
  
  
  System.out.println("Notes créées: " + noteRepository.count());
  System.out.println("Moyenne générale: " + noteRepository.getMoyenneGenerale());
        
        
        System.out.println("=== CREDENTIALS FOR LOGIN ===");
        System.out.println("ADMIN:");
        System.out.println("  Username (email): admin@centre.fr");
        System.out.println("  Username (matricule): ADMIN001");
        System.out.println("  Password: admin123");
        System.out.println("STUDENT:");
        System.out.println("  Username: jean.dupont@email.com");
        System.out.println("  Password: etudiant123");
        System.out.println("=============================");
        System.out.println("Données initiales créées avec succès!");
    }
}