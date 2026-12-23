package com.example.demo.Repository;

import com.example.demo.Model.Equipe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {
    boolean existsByNom(String nom);
}