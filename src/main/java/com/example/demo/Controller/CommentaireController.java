package com.example.demo.Controller;

import com.example.demo.Model.Commentaire;
import com.example.demo.Model.Joueur;
import com.example.demo.Repository.CommentaireRepository;
import com.example.demo.Repository.JoueurRepository;
import com.example.demo.Security.AccesEquipe;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/joueurs/{joueurId}/commentaires")
@PreAuthorize("hasRole('ENTRAINEUR')")
public class CommentaireController {

    public record CommentaireRequest(String texte) {}

    private final CommentaireRepository commentaireRepository;
    private final JoueurRepository joueurRepository;
    private final AccesEquipe accesEquipe;

    public CommentaireController(CommentaireRepository commentaireRepository,
                                 JoueurRepository joueurRepository, AccesEquipe accesEquipe) {
        this.commentaireRepository = commentaireRepository;
        this.joueurRepository = joueurRepository;
        this.accesEquipe = accesEquipe;
    }

    @GetMapping
    public List<Commentaire> historique(@PathVariable Long joueurId) {
        trouverMonJoueur(joueurId);
        return commentaireRepository.findByJoueurIdOrderByIdDesc(joueurId);
    }

    @GetMapping("/actuel")
    public Commentaire actuel(@PathVariable Long joueurId) {
        trouverMonJoueur(joueurId);
        return commentaireRepository.findFirstByJoueurIdOrderByIdDesc(joueurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Ce joueur n'a encore aucun commentaire"));
    }

    @PostMapping
    public Commentaire ajouter(@PathVariable Long joueurId, @RequestBody CommentaireRequest request) {
        Joueur joueur = trouverMonJoueur(joueurId);

        if (request.texte() == null || request.texte().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le commentaire ne peut pas être vide");
        }
        if (request.texte().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le commentaire ne peut pas dépasser 1000 caractères");
        }

        Commentaire commentaire = new Commentaire();
        commentaire.setJoueur(joueur);
        commentaire.setTexte(request.texte().trim());
        commentaire.setDateCommentaire(LocalDateTime.now());
        return commentaireRepository.save(commentaire);
    }

    private Joueur trouverMonJoueur(Long joueurId) {
        Joueur joueur = joueurRepository.findById(joueurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Joueur introuvable"));
        accesEquipe.verifier(joueur.getEquipe());
        return joueur;
    }
}