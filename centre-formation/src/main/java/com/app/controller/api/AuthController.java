package com.app.controller.api;

import com.app.model.entity.User;
import com.app.repository.UserRepository;
import com.app.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
// CORS is handled by API Gateway
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil,
                          UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        var principal = auth.getPrincipal();
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        String token = jwtUtil.generateToken(request.getUsername(), roles);
        return ResponseEntity.ok(new AuthResponse(token, "Bearer", roles));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Email already in use");
        }
        User u = request.toUser();
        u.setMotDePasse(passwordEncoder.encode(request.getPassword()));
        userRepository.save(u);
        return ResponseEntity.ok("registered");
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not authenticated");
        }
        
        String username = authentication.getName();
        User user = userRepository.findByEmail(username).orElse(null);
        
        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }
        
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(new UserInfoResponse(
            user.getId(),
            user.getEmail(),
            user.getNom(),
            user.getPrenom(),
            roles
        ));
    }

}

class AuthRequest {
    private String username;
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

class AuthResponse {
    private String token;
    private String type;
    private List<String> roles;

    public AuthResponse(String token, String type, List<String> roles) {
        this.token = token; this.type = type; this.roles = roles;
    }

    public String getToken() { return token; }
    public String getType() { return type; }
    public List<String> getRoles() { return roles; }
}

class RegisterRequest {
    private String email;
    private String password;
    private String nom;
    private String prenom;
    private String role; // e.g. ADMIN, FORMATEUR, ETUDIANT

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public User toUser() {
        com.app.model.enumeration.Role r = null;
        try { r = com.app.model.enumeration.Role.valueOf(this.role); } catch (Exception ignored) {}
        if (r == com.app.model.enumeration.Role.ADMIN) {
            com.app.model.entity.Admin u = new com.app.model.entity.Admin();
            u.setEmail(this.email);
            u.setNom(this.nom);
            u.setPrenom(this.prenom);
            u.setMotDePasse(this.password);
            u.setRole(r);
            return u;
        } else if (r == com.app.model.enumeration.Role.FORMATEUR) {
            com.app.model.entity.Formateur u = new com.app.model.entity.Formateur();
            u.setEmail(this.email);
            u.setNom(this.nom);
            u.setPrenom(this.prenom);
            u.setMotDePasse(this.password);
            u.setRole(r);
            u.setSpecialite("");
            return u;
        } else {
            com.app.model.entity.Etudiant u = new com.app.model.entity.Etudiant();
            u.setEmail(this.email);
            u.setNom(this.nom);
            u.setPrenom(this.prenom);
            u.setMotDePasse(this.password);
            u.setRole(com.app.model.enumeration.Role.ETUDIANT);
            u.setMatricule("M-" + System.currentTimeMillis());
            return u;
        }
    }
}

class UserInfoResponse {
    private Long id;
    private String email;
    private String nom;
    private String prenom;
    private List<String> roles;

    public UserInfoResponse(Long id, String email, String nom, String prenom, List<String> roles) {
        this.id = id;
        this.email = email;
        this.nom = nom;
        this.prenom = prenom;
        this.roles = roles;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public List<String> getRoles() { return roles; }
}
