package com.example.demo.Repository;

import com.example.demo.Model.Joueur;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JoueurRepository extends JpaRepository<Joueur, Long> {
    List<Joueur> findByEquipeId(Long equipeId);
}