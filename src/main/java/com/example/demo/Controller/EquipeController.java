package com.example.demo.Controller;

import com.example.demo.Model.Equipe;
import com.example.demo.Repository.EquipeRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/equipes")
public class EquipeController {

    private final EquipeRepository equipeRepository;

    public EquipeController(EquipeRepository equipeRepository) {
        this.equipeRepository = equipeRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('JOUEUR', 'ENTRAINEUR')")
    public List<Equipe> getAll() {
        return equipeRepository.findAll();
    }
}