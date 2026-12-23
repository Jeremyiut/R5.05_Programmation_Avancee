package com.example.demo.Controller;

import com.example.demo.Model.Match;
import com.example.demo.Repository.MatchRepository;
import com.example.demo.Repository.SelectionRepository;
import com.example.demo.Security.AccesEquipe;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/matchs")
@PreAuthorize("hasRole('ENTRAINEUR')")
public class MatchController {

    public record ResultatRequest(Integer scoreEquipe, Integer scoreAdversaire) {}

    private final MatchRepository matchRepository;
    private final SelectionRepository selectionRepository;
    private final AccesEquipe accesEquipe;

    public MatchController(MatchRepository matchRepository, SelectionRepository selectionRepository,
                           AccesEquipe accesEquipe) {
        this.matchRepository = matchRepository;
        this.selectionRepository = selectionRepository;
        this.accesEquipe = accesEquipe;
    }

    // Calendrier : toutes les équipes, ou une seule avec ?equipeId=
    @GetMapping
    @PreAuthorize("hasAnyRole('JOUEUR', 'ENTRAINEUR')")
    public List<Match> getAll(@RequestParam(required = false) Long equipeId) {
        return equipeId == null ? matchRepository.findAll() : matchRepository.findByEquipeId(equipeId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('JOUEUR', 'ENTRAINEUR')")
    public Match getById(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    public Match create(@RequestBody Match match) {
        if (match.getDateMatch() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date du match est obligatoire");
        }
        boolean aUnScore = match.getScoreEquipe() != null || match.getScoreAdversaire() != null;
        if (aUnScore && !dejaJoue(match)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un match à venir ne peut pas avoir de résultat");
        }
        match.setId(null);
        match.setEquipe(accesEquipe.monEquipe());
        return matchRepository.save(match);
    }

    @PutMapping("/{id}")
    public Match update(@PathVariable Long id, @RequestBody Match updated) {
        Match match = trouverLeMien(id);
        exigerMatchAVenir(match);

        List<String> manquants = new ArrayList<>();
        if (updated.getDateMatch() == null) manquants.add("dateMatch");
        if (updated.getAdversaire() == null || updated.getAdversaire().isBlank()) manquants.add("adversaire");
        if (updated.getLieu() == null || updated.getLieu().isBlank()) manquants.add("lieu");
        if (!manquants.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un PUT remplace tout le match, champs obligatoires manquants : " + String.join(", ", manquants));
        }
        exigerDateFuture(updated.getDateMatch());

        match.setDateMatch(updated.getDateMatch());
        match.setAdversaire(updated.getAdversaire());
        match.setLieu(updated.getLieu());
        return matchRepository.save(match);
    }

    @PatchMapping("/{id}")
    public Match patch(@PathVariable Long id, @RequestBody Match partial) {
        Match match = trouverLeMien(id);
        exigerMatchAVenir(match);

        if (partial.getDateMatch() != null) {
            exigerDateFuture(partial.getDateMatch());
            match.setDateMatch(partial.getDateMatch());
        }
        if (partial.getAdversaire() != null) match.setAdversaire(partial.getAdversaire());
        if (partial.getLieu() != null) match.setLieu(partial.getLieu());
        return matchRepository.save(match);
    }

    @PutMapping("/{id}/resultat")
    public Match saisirResultat(@PathVariable Long id, @RequestBody ResultatRequest resultat) {
        Match match = trouverLeMien(id);
        if (!dejaJoue(match)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Le match n'a pas encore eu lieu : impossible de saisir un résultat");
        }
        if (resultat.scoreEquipe() == null || resultat.scoreAdversaire() == null
                || resultat.scoreEquipe() < 0 || resultat.scoreAdversaire() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Les deux scores sont obligatoires et doivent être positifs ou nuls");
        }
        match.setScoreEquipe(resultat.scoreEquipe());
        match.setScoreAdversaire(resultat.scoreAdversaire());
        return matchRepository.save(match);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        Match match = trouverLeMien(id);
        exigerMatchAVenir(match);
        // La feuille de match part avec le match (sinon la clé étrangère bloque la suppression)
        selectionRepository.deleteAll(selectionRepository.findByMatchId(id));
        matchRepository.delete(match);
    }

    private Match trouver(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match introuvable"));
    }

    private Match trouverLeMien(Long id) {
        Match match = trouver(id);
        accesEquipe.verifier(match.getEquipe());
        return match;
    }

    private boolean dejaJoue(Match match) {
        return !match.getDateMatch().isAfter(LocalDateTime.now());
    }

    private void exigerMatchAVenir(Match match) {
        if (dejaJoue(match)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce match a déjà eu lieu : il ne peut plus être modifié ni supprimé");
        }
    }

    private void exigerDateFuture(LocalDateTime date) {
        if (date == null || !date.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date du match doit être dans le futur");
        }
    }
}