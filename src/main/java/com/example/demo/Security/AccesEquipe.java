package com.example.demo.Security;
import com.example.demo.Model.Equipe;
import com.example.demo.Model.Utilisateur;
import com.example.demo.Repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AccesEquipe {

    private final UtilisateurRepository utilisateurRepository;

    public AccesEquipe(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    public Equipe monEquipe() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByUsername(username)
                .map(Utilisateur::getEquipe)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Accès réservé à un entraîneur disposant d'une équipe"));
    }

    public void verifier(Equipe equipe) {
        if (!monEquipe().getId().equals(equipe.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Accès refusé : cette ressource appartient à une autre équipe");
        }
    }
}