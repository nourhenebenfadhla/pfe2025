package com.example.pfe2.controller;
import com.example.pfe2.entity.CompteSIF;
import com.example.pfe2.service.SIF_Consumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
@RequestMapping("/verificateur")
@PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR', 'COLLATEUR')")

@Controller
public class CompteSIFController {

    private final SIF_Consumer sifConsumer;

    @Autowired
    public CompteSIFController(SIF_Consumer sifConsumer) {
        this.sifConsumer = sifConsumer;
    }

    // Méthode pour afficher le formulaire
    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR', 'COLLATEUR')")

    @GetMapping("/form")
    public String afficherFormulaire(Model model) {
        model.addAttribute("compte", new CompteSIF());
        return "verificateur/form";  // Ceci rend le fichier form.html dans templates/verificateur/
    }

    // Méthode pour traiter le formulaire de soumission
    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR', 'COLLATEUR')")
    @PostMapping("/sif/enregistrer")
    public String enregistrerCompte(@ModelAttribute CompteSIF compte, Model model) {
        String result = sifConsumer.ajouterCompteSIF(compte);

        if (result.contains("succès")) {
            model.addAttribute("success", result);
        } else {
            model.addAttribute("error", result);
        }

        return "verificateur/form";  // Redirige vers le même formulaire avec message de succès/erreur
    }
}
