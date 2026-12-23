package com.example.demo.Controller;

import com.example.demo.Model.Joueur;
import com.example.demo.Model.Match;
import com.example.demo.Model.Selection;
import com.example.demo.Repository.JoueurRepository;
import com.example.demo.Repository.MatchRepository;
import com.example.demo.Repository.SelectionRepository;
import com.example.demo.Security.AccesEquipe;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/statistiques")
@PreAuthorize("hasRole('ENTRAINEUR')")
public class StatistiqueController {

    public record StatistiquesEquipe(long matchsJoues, long matchsAvecResultat,
                                     long victoires, long nuls, long defaites,
                                     double pourcentageVictoires, double pourcentageNuls,
                                     double pourcentageDefaites) {}

    public record StatistiquesJoueur(Long joueurId, String nom, String prenom, String statut,
                                     String posteprefere, long titularisations, long remplacements,
                                     Double moyenneEvaluations, Double pourcentageVictoires,
                                     int selectionsConsecutives) {}

    private final MatchRepository matchRepository;
    private final SelectionRepository selectionRepository;
    private final JoueurRepository joueurRepository;
    private final AccesEquipe accesEquipe;

    public StatistiqueController(MatchRepository matchRepository, SelectionRepository selectionRepository,
                                 JoueurRepository joueurRepository, AccesEquipe accesEquipe) {
        this.matchRepository = matchRepository;
        this.selectionRepository = selectionRepository;
        this.joueurRepository = joueurRepository;
        this.accesEquipe = accesEquipe;
    }

    @GetMapping("/matchs")
    public StatistiquesEquipe statistiquesMatchs() {
        List<Match> matchsJoues = matchRepository.findByEquipeIdAndDateMatchLessThanEqualOrderByDateMatchAsc(
                accesEquipe.monEquipe().getId(), LocalDateTime.now());

        long victoires = 0;
        long nuls = 0;
        long defaites = 0;
        for (Match match : matchsJoues) {
            if (match.getScoreEquipe() == null || match.getScoreAdversaire() == null) {
                continue;
            }
            if (match.getScoreEquipe() > match.getScoreAdversaire()) {
                victoires++;
            } else if (match.getScoreEquipe() < match.getScoreAdversaire()) {
                defaites++;
            } else {
                nuls++;
            }
        }
        long avecResultat = victoires + nuls + defaites;

        return new StatistiquesEquipe(matchsJoues.size(), avecResultat, victoires, nuls, defaites,
                pourcentage(victoires, avecResultat),
                pourcentage(nuls, avecResultat),
                pourcentage(defaites, avecResultat));
    }

    @GetMapping("/joueurs")
    public List<StatistiquesJoueur> statistiquesJoueurs() {
        Long equipeId = accesEquipe.monEquipe().getId();
        LocalDateTime maintenant = LocalDateTime.now();
        List<Match> matchsJoues = matchRepository
                .findByEquipeIdAndDateMatchLessThanEqualOrderByDateMatchAsc(equipeId, maintenant);
        List<StatistiquesJoueur> tableau = new ArrayList<>();

        for (Joueur joueur : joueurRepository.findByEquipeId(equipeId)) {
            long titularisations = 0;
            long remplacements = 0;
            int sommeNotes = 0;
            int nombreNotes = 0;
            long matchsAvecResultat = 0;
            long victoires = 0;

            for (Selection selection : selectionRepository.findByJoueurId(joueur.getId())) {
                Match match = selection.getMatch();
                if (match.getDateMatch().isAfter(maintenant)) {
                    continue;
                }
                if (selection.isTitulaire()) {
                    titularisations++;
                } else {
                    remplacements++;
                }
                if (selection.getNote() != null) {
                    sommeNotes += selection.getNote();
                    nombreNotes++;
                }
                if (match.getScoreEquipe() != null && match.getScoreAdversaire() != null) {
                    matchsAvecResultat++;
                    if (match.getScoreEquipe() > match.getScoreAdversaire()) {
                        victoires++;
                    }
                }
            }

            Double moyenne = null;
            if (nombreNotes > 0) {
                moyenne = Math.round(sommeNotes * 100.0 / nombreNotes) / 100.0;
            }
            Double pourcentageVictoires = null;
            if (matchsAvecResultat > 0) {
                pourcentageVictoires = pourcentage(victoires, matchsAvecResultat);
            }

            int serie = 0;
            for (Match match : matchsJoues) {
                if (selectionRepository.existsByMatchIdAndJoueurId(match.getId(), joueur.getId())) {
                    serie++;
                } else {
                    serie = 0;
                }
            }

            tableau.add(new StatistiquesJoueur(
                    joueur.getId(), joueur.getNom(), joueur.getPrenom(),
                    Boolean.TRUE.equals(joueur.getActif()) ? "Actif" : "Inactif",
                    joueur.getPoste(),
                    titularisations, remplacements, moyenne, pourcentageVictoires, serie));
        }
        return tableau;
    }

    private double pourcentage(long partie, long total) {
        if (total == 0) {
            return 0.0;
        }
        return Math.round(partie * 1000.0 / total) / 10.0;
    }
}