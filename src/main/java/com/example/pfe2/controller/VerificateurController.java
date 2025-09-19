package com.example.pfe2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/verificateur")
public class VerificateurController {

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("message", "Bienvenue sur le tableau de bord du Vérificateur !");
        return "verificateur/dashboard";  // Vue du tableau de bord Verificateur
    }
}
