package com.example.pfe2.controller;

import com.example.pfe2.entity.CertificationRequest;
import com.example.pfe2.service.PKI_ConsumerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin-pki")
public class AdminPkiController {
    @Autowired
    private PKI_ConsumerService pkiConsumerService;
    // Route pour le tableau de bord de l'Adminstrateur PKI
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Ajout d'attributs au modèle, si nécessaire
        model.addAttribute("message", "Bienvenue sur le tableau de bord ADMINSTRATEUR_PKI !");
        return "admin-pki/dashboard";  // Retourner la vue (template Thymeleaf)
    }
    @GetMapping("/certificats")
    public String afficherPageCertificats(Model model) {
        List<Map<String, Object>> certificats = pkiConsumerService.getCertificatesByState("valid");
        model.addAttribute("certificats", certificats);
        return "admin-pki/certificats";
    }

    // Route pour obtenir les certificats en fonction de l'état
    @GetMapping("/certificates")
    public ResponseEntity<?> getCertificatesByState(@RequestParam(defaultValue = "valid") String state) {
        try {
            List<Map<String, Object>> certs = pkiConsumerService.getCertificatesByState(state);
            return ResponseEntity.ok(certs); // Renvoie la liste des certificats au format JSON
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération des certificats."));
        }

    }




}
