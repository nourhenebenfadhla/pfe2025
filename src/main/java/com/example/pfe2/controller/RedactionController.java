package com.example.pfe2.controller;
import com.example.pfe2.service.CustomUserDetails;
import com.example.pfe2.service.PKI_ConsumerService;
import com.example.pfe2.service.SIF_Consumer;
import com.example.pfe2.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/verificateur/redaction")
public class RedactionController {

    @Autowired
    private UserService userService;

    @Autowired
    private SIF_Consumer sifConsumer;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PKI_ConsumerService pkiConsumerService;

    private static final String PYTHON_API_URL = "http://localhost:5000/generate-csr";  // URL de l'API Flask

    // Méthode pour obtenir le nom d'utilisateur authentifié
    private String getAuthenticatedUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

    // Méthode pour obtenir l'email de l'utilisateur authentifié
    private String getAuthenticatedEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            return ((CustomUserDetails) auth.getPrincipal()).getEmail();
        }
        return null;
    }
    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR','collateur')")

    // Affiche le formulaire de génération de CSR
    @GetMapping("/generate-csr")
    public String showForm(Model model) {
        return "verificateur/generate-csr-form";  // Retourne le nom du template Thymeleaf
    }
    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR','collateur')")

    // Gère la soumission du formulaire de génération de CSR
    @PostMapping("/generate-csr")
    public String generateCSR(
            @RequestParam String commonName,
            @RequestParam String emailAddress,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String passwordRequest,
            Model model) {

        // Vérifier si les mots de passe correspondent
        if (!password.equals(confirmPassword)) {
            model.addAttribute("message", "Les mots de passe ne correspondent pas.");
            return "verificateur/generate-csr-result";  // Retourne le formulaire avec un message d'erreur
        }

        // Vérifier si un certificat existe déjà pour cet utilisateur
        Map<String, String> response = pkiConsumerService.generateCSR(Map.of(
                "commonName", commonName,
                "emailAddress", emailAddress,
                "password", password,
                "confirmPassword", confirmPassword,
                "passwordRequest", passwordRequest
        ));

        // Passer le message d'erreur ou de succès au modèle
        if (response.containsKey("error")) {
            model.addAttribute("message", response.get("error"));
        } else if (response.containsKey("message")) {
            model.addAttribute("message", response.get("message"));
        }

        // Si la génération du CSR a réussi, récupérer les données utilisateur
        if (!response.containsKey("error")) {
            // Récupérer les informations utilisateur sans le CSR
            Map<String, String> userData = pkiConsumerService.getUserData(emailAddress);
            if (userData.containsKey("error")) {
                model.addAttribute("userError", userData.get("error"));
            } else {
                model.addAttribute("userData", userData);  // Passer les données utilisateur au modèle
            }
        }

        return "verificateur/generate-csr-result";  // Retourne le formulaire avec un message
    }
    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR', 'COLLATEUR')")

    // Affiche les données CSR de l'utilisateur connecté
    @GetMapping("/view-csr")
    public String viewCSR(Model model) {
        String username = getAuthenticatedUsername();

        // Si aucun utilisateur n'est authentifié
        if (username == null) {
            model.addAttribute("error", "Utilisateur non authentifié");
            return "errorPage";
        }

        // Récupérer l'email de l'utilisateur authentifié à partir de la base de données
        String email = userService.getEmailByUsername(username);

        // Vérifier si l'email a été récupéré
        if (email == null) {
            model.addAttribute("error", "Email de l'utilisateur introuvable");
            return "errorPage";
        }

        // Encoder l'email pour l'utiliser dans l'URL
        String encodedEmail = URLEncoder.encode(email, StandardCharsets.UTF_8);
        String pythonApiUrl = "http://localhost:5000/get-csr-data?email=" + encodedEmail;

        try {
            // Effectuer l'appel à l'API Python pour récupérer les données du CSR
            ResponseEntity<Map> response = restTemplate.exchange(
                    pythonApiUrl,
                    HttpMethod.GET,
                    null,  // Pas besoin de corps pour une requête GET
                    Map.class
            );

            // Vérifier le code de statut HTTP
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, String> responseBody = response.getBody();
                if (responseBody != null && responseBody.containsKey("EmailAddress")) {
                    model.addAttribute("subject", responseBody);  // Passer les données du subject au modèle
                } else {
                    model.addAttribute("error", "Erreur lors de la récupération des données du CSR");
                }
            } else {
                model.addAttribute("error", "Erreur de communication avec l'API Flask : " + response.getStatusCode());
            }
        } catch (Exception e) {
            model.addAttribute("error", "Erreur de communication avec le serveur PKI : " + e.getMessage());
        }

        return "verificateur/view-csr";
    }



    // Classe pour gérer les réponses de succès
    class SuccessResponse {
        private String message;

        public SuccessResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }



    @GetMapping("/generate-pfx")
    public String showPfxForm(Model model) {
        return "collateur/generate-pfx";
    }

    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR')")

    @PostMapping("/generate-pfx")
    public String handlePfxGeneration(@RequestParam("password") String password,
                                      @RequestParam("username") String username,
                                      Model model) {
        try {
            String result = sifConsumer.generatePfxCertificate(password,username); // Utilise l'email fourni

            if (result.equals("ALREADY_EXISTS")) {
                List<String> existingCerts = sifConsumer.getExistingCertificates(username);
                model.addAttribute("certificats", existingCerts);
                model.addAttribute("message", "Un certificat existe déjà.");
            } else if (result.equals("ERROR")) {
                model.addAttribute("message", "Erreur : Le certificat est invalide ou la génération a échoué.");
            } else {
                model.addAttribute("message", "Certificat PFX généré avec succès !");
            }

        } catch (Exception e) {
            model.addAttribute("message", "Une erreur est survenue : " + e.getMessage());
        }

        return "collateur/generate-pfx";
    }

}
