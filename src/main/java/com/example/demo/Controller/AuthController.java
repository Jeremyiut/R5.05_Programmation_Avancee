package com.example.demo.Controller;

import com.example.demo.Model.Equipe;
import com.example.demo.Model.Role;
import com.example.demo.Model.Utilisateur;
import com.example.demo.Repository.EquipeRepository;
import com.example.demo.Repository.UtilisateurRepository;
import com.example.demo.Security.JwtDTO;
import com.example.demo.Security.TokenGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public record RegisterRequest(String username, String password, String role, String nomEquipe) {}
    public record RegisterResponse(Long id, String username, Role role, Long equipeId) {}
    public record LoginRequest(String username, String password) {}

    private final UtilisateurRepository utilisateurRepository;
    private final EquipeRepository equipeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenGenerator tokenGenerator;

    public AuthController(UtilisateurRepository utilisateurRepository, EquipeRepository equipeRepository,
                          PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                          TokenGenerator tokenGenerator) {
        this.utilisateurRepository = utilisateurRepository;
        this.equipeRepository = equipeRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenGenerator = tokenGenerator;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RegisterResponse register(@RequestBody RegisterRequest request) {
        String username = request.username() == null ? "" : request.username().trim();
        if (username.isEmpty() || username.length() > 50) {
            throw erreur(HttpStatus.BAD_REQUEST, "Le nom d'utilisateur est obligatoire (50 caractères maximum)");
        }
        String password = request.password();
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw erreur(HttpStatus.BAD_REQUEST, "Le mot de passe doit faire entre 8 et 72 caractères");
        }
        Role role = lireRole(request.role());
        if (utilisateurRepository.existsByUsername(username)) {
            throw erreur(HttpStatus.CONFLICT, "Ce nom d'utilisateur est déjà pris");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(username);
        utilisateur.setMotDePasse(passwordEncoder.encode(password));
        utilisateur.setRole(role);

        if (role == Role.ENTRAINEUR) {
            String nomEquipe = request.nomEquipe() == null ? "" : request.nomEquipe().trim();
            if (nomEquipe.isEmpty() || nomEquipe.length() > 100) {
                throw erreur(HttpStatus.BAD_REQUEST, "Un entraîneur doit fournir un nomEquipe (100 caractères maximum)");
            }
            if (equipeRepository.existsByNom(nomEquipe)) {
                throw erreur(HttpStatus.CONFLICT, "Ce nom d'équipe est déjà pris");
            }
            Equipe equipe = new Equipe();
            equipe.setNom(nomEquipe);
            utilisateur.setEquipe(equipeRepository.save(equipe));
        }
        utilisateurRepository.save(utilisateur);

        Long equipeId = utilisateur.getEquipe() == null ? null : utilisateur.getEquipe().getId();
        return new RegisterResponse(utilisateur.getId(), username, role, equipeId);
    }

    @PostMapping("/login")
    public JwtDTO login(@RequestBody LoginRequest request) {
        if (request.username() == null || request.password() == null) {
            throw erreur(HttpStatus.BAD_REQUEST, "username et password sont obligatoires");
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));

            List<String> roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(a -> a.startsWith("ROLE_"))
                    .toList();

            return new JwtDTO(tokenGenerator.generateJwtToken(authentication), authentication.getName(), roles);
        } catch (AuthenticationException e) {
            throw erreur(HttpStatus.UNAUTHORIZED, "Nom d'utilisateur ou mot de passe incorrect");
        }
    }

    private Role lireRole(String role) {
        try {
            return Role.valueOf(role.trim().toUpperCase());
        } catch (NullPointerException | IllegalArgumentException e) {
            throw erreur(HttpStatus.BAD_REQUEST, "Le rôle doit être JOUEUR ou ENTRAINEUR");
        }
    }

    private ResponseStatusException erreur(HttpStatus statut, String message) {
        return new ResponseStatusException(statut, message);
    }
}