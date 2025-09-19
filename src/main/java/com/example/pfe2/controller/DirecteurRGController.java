package com.example.pfe2.controller;

import com.example.pfe2.entity.ConsultationRequest;
import com.example.pfe2.responses.ConsultationResponse;
import com.example.pfe2.service.DRG_Consumer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DirecteurRGController {

    private final DRG_Consumer drgConsumer;

    public DirecteurRGController(DRG_Consumer drgConsumer) {
        this.drgConsumer = drgConsumer;
    }

    @GetMapping("/consultation-titre")
    public String consultationTitre(Model model) {
        // Récupérer l'utilisateur connecté
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        // Ajouter les attributs au modèle
        model.addAttribute("username", username);
        model.addAttribute("consultationRequest", new ConsultationRequest());

        return "directeur/consultation-titre";  // le chemin vers ta page Thymeleaf
    }

    // Reçoit le formulaire, appelle le service et redirige vers le PDF ou affiche un message d’erreur
    @PostMapping("/getInscriptionByTitre")
    public String getInscriptionByTitre(@ModelAttribute ConsultationRequest request, Model model) {
        ConsultationResponse response = drgConsumer.getInscriptionByTitre(request);

        if (response == null || response.getPageGardeUrl() == null) {
            model.addAttribute("error", "Aucun PDF trouvé pour ce NSS et cette direction.");
            model.addAttribute("consultationRequest", request); // pour garder les valeurs saisies
            return "directeur/consultation-titre";  // retourne au formulaire avec message d’erreur
        }

        System.out.println("URL PDF reçue : " + response.getPageGardeUrl());
        return "redirect:" + response.getPageGardeUrl();  // redirige vers le PDF
    }
}
