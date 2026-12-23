package com.example.demo.Controller;

import com.example.demo.Model.Joueur;
import com.example.demo.Repository.CommentaireRepository;
import com.example.demo.Repository.JoueurRepository;
import com.example.demo.Repository.SelectionRepository;
import com.example.demo.Security.AccesEquipe;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/joueurs")
@PreAuthorize("hasRole('ENTRAINEUR')")
public class JoueurController {

    private final JoueurRepository joueurRepository;
    private final SelectionRepository selectionRepository;
    private final CommentaireRepository commentaireRepository;
    private final AccesEquipe accesEquipe;

    public JoueurController(JoueurRepository joueurRepository, SelectionRepository selectionRepository,
                            CommentaireRepository commentaireRepository, AccesEquipe accesEquipe) {
        this.joueurRepository = joueurRepository;
        this.selectionRepository = selectionRepository;
        this.commentaireRepository = commentaireRepository;
        this.accesEquipe = accesEquipe;
    }

    @GetMapping
    public List<Joueur> getAll() {
        return joueurRepository.findByEquipeId(accesEquipe.monEquipe().getId());
    }

    @GetMapping("/{id}")
    public Joueur getById(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    public Joueur create(@RequestBody Joueur joueur) {
        if (joueur.getActif() == null) {
            joueur.setActif(true);
        }
        joueur.setId(null);
        joueur.setEquipe(accesEquipe.monEquipe());
        return joueurRepository.save(joueur);
    }

    @PutMapping("/{id}")
    public Joueur update(@PathVariable Long id, @RequestBody Joueur updated) {
        Joueur joueur = trouver(id);

        List<String> manquants = new ArrayList<>();
        if (updated.getNom() == null || updated.getNom().isBlank()) manquants.add("nom");
        if (updated.getPrenom() == null || updated.getPrenom().isBlank()) manquants.add("prenom");
        if (updated.getPoste() == null || updated.getPoste().isBlank()) manquants.add("poste");
        if (updated.getNumero() == null) manquants.add("numero");
        if (updated.getActif() == null) manquants.add("actif");
        if (!manquants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un PUT remplace tout le joueur, champs obligatoires manquants : " + String.join(", ", manquants));
        }

        joueur.setNom(updated.getNom());
        joueur.setPrenom(updated.getPrenom());
        joueur.setPoste(updated.getPoste());
        joueur.setNumero(updated.getNumero());
        joueur.setActif(updated.getActif());
        return joueurRepository.save(joueur);
    }

    @PatchMapping("/{id}")
    public Joueur patch(@PathVariable Long id, @RequestBody Joueur partial) {
        Joueur joueur = trouver(id);
        if (partial.getNom() != null) joueur.setNom(partial.getNom());
        if (partial.getPrenom() != null) joueur.setPrenom(partial.getPrenom());
        if (partial.getPoste() != null) joueur.setPoste(partial.getPoste());
        if (partial.getNumero() != null) joueur.setNumero(partial.getNumero());
        if (partial.getActif() != null) joueur.setActif(partial.getActif());
        return joueurRepository.save(joueur);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        Joueur joueur = trouver(id);
        if (selectionRepository.existsByJoueurId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Impossible de supprimer ce joueur : il a déjà participé à un match");
        }
        commentaireRepository.deleteAll(commentaireRepository.findByJoueurIdOrderByIdDesc(id));
        joueurRepository.delete(joueur);
    }

    // Trouve le joueur ET vérifie qu'il est dans mon équipe
    private Joueur trouver(Long id) {
        Joueur joueur = joueurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Joueur introuvable"));
        accesEquipe.verifier(joueur.getEquipe());
        return joueur;
    }
}