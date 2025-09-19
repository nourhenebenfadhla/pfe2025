package com.example.pfe2.controller;
import com.example.pfe2.repository.MinuteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;

import com.example.pfe2.dto.MinuteDTO;
import com.example.pfe2.entity.Employee;
import com.example.pfe2.entity.Minute;
import com.example.pfe2.repository.EmployeeRepository;
import com.example.pfe2.service.SIF_Consumer;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.UrlResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RequestMapping({"/verificateur", "/collateur"})
@Controller
public class MinuteController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SIF_Consumer sifConsumer;
    @Autowired
    private MinuteRepository minuteRepository;

    @Autowired
    private RestTemplate restTemplate;
    private final String FASTAPI_URL = "http://localhost:8000/collationner";

    // Page pour afficher la liste des minutes
    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR', 'COLLATEUR')")
    @GetMapping("/liste_minutes")
    public String listeMinutes(Model model, Principal principal) {
        String username = principal.getName();
        Optional<Employee> employeOpt = employeeRepository.findByUsername(username);

        if (employeOpt.isPresent()) {
            Employee employe = employeOpt.get();
            model.addAttribute("username", employe.getUsername());
            model.addAttribute("email", employe.getEmail());
            model.addAttribute("grade", employe.getGrade());

            model.addAttribute("employeeId", employe.getId());
        } else {
            // Affichage d'un message d'erreur plus clair
            model.addAttribute("error", "L'employé connecté n'a pas été trouvé dans la base de données.");
            return "error"; // Ou rediriger vers une autre page, comme un formulaire de gestion des utilisateurs
        }

        return "verificateur/formulaire"; // Le nom du fichier Thymeleaf pour la page
    }

    // Récupérer les minutes par date
    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR')")
    @PostMapping("/recuperer-minutes")
    public String getMinutes(@RequestParam("employeeId") Long employeeId,
                             @RequestParam("date") String date,
                             Model model) {

        // Convertir la date au format LocalDate
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(date, formatter);
        } catch (Exception e) {
            model.addAttribute("error", "Format de date invalide.");
            return "verificateur/liste_minutes";
        }

        // URL pour récupérer les minutes
        String getApiUrl = "http://localhost:5000/get-minutes-by-date/" + parsedDate.toString();

        try {
            // Requête GET pour récupérer les minutes par date
            ResponseEntity<MinuteDTO[]> response = restTemplate.getForEntity(getApiUrl, MinuteDTO[].class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                model.addAttribute("minutes", Arrays.asList(response.getBody()));
                model.addAttribute("formSubmitted", true);  // <-- Ajout ici
            } else {
                model.addAttribute("error", "Aucune minute trouvée.");
            }

        } catch (Exception e) {
            model.addAttribute("error", "Erreur de communication avec l'API.");
        }

        return "verificateur/liste_minutes";
    }

    // Signer une minute
    @PreAuthorize("hasAnyRole('VERIFICATEUR', 'REDACTEUR', 'SUPER_VERIFICATEUR', 'COLLATEUR')")
    @PostMapping("/signer-minute")
    public String signerMinute(@RequestParam("numerodit") String numerodit,
                               Model model,
                               Principal principal) {  // <- injection de Principal

        String username = principal.getName();  // récupère le nom utilisateur connecté

        System.out.println("=== Début de signerMinute ===");
        System.out.println("numerodit reçu : " + numerodit);
        System.out.println("username connecté (non reçu en param) : " + username);

        String signApiUrl = "http://localhost:5000/sign-minute";

        // Construire le payload JSON
        Map<String, Object> payload = new HashMap<>();
        payload.put("numerodit", numerodit);
        payload.put("username", username);

        // Pour debug : afficher le JSON construit
        try {
            ObjectMapper mapper = new ObjectMapper();
            String jsonPayload = mapper.writeValueAsString(payload);
            System.out.println("Payload JSON envoyé à Flask : " + jsonPayload);
        } catch (Exception e) {
            System.err.println("Erreur lors de la conversion du payload en JSON : " + e.getMessage());
        }

        // Préparer les headers JSON
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(signApiUrl, request, Map.class);

            int status = response.getStatusCodeValue();
            Map<String, Object> body = response.getBody();

            System.out.println("Réponse Flask status : " + status);
            System.out.println("Réponse Flask body : " + body);

            if (status == 200) {
                if (body != null) {
                    String message = (String) body.get("message");
                    String signature = (String) body.get("signature");

                    model.addAttribute("message", message);
                    model.addAttribute("signature", signature);
                    model.addAttribute("formSubmitted", true);

                    String getOneMinuteUrl = "http://localhost:5000/get-minute/" + numerodit;
                    ResponseEntity<MinuteDTO> minuteResponse = restTemplate.getForEntity(getOneMinuteUrl, MinuteDTO.class);

                    if (minuteResponse.getStatusCode().is2xxSuccessful() && minuteResponse.getBody() != null) {
                        MinuteDTO minuteSignee = minuteResponse.getBody();
                        minuteSignee.setVrefus(null);

                        // ✅ Ajout de la vérification si elle est déjà signée :
                        if ("signée".equals(minuteSignee.getStatut())) {
                            model.addAttribute("error", "Cette minute est déjà signée.");
                        } else {
                            model.addAttribute("minute", minuteSignee);
                        }
                    } else {
                        model.addAttribute("error", "Minute signée non trouvée.");
                    }
                } else {
                    model.addAttribute("error", "Réponse vide de l'API.");
                }
            } else if (status == 400 || status == 404 || status == 500) {
                String error = body != null && body.get("error") != null ? (String) body.get("error") : "Erreur inconnue";
                model.addAttribute("error", "Erreur API : " + error);
            } else {
                model.addAttribute("error", "Erreur inattendue. Statut HTTP : " + status);
            }
        } catch (Exception e) {
            System.err.println("Exception lors de la communication avec Flask : " + e.getMessage());
            model.addAttribute("error", "Erreur communication API : " + e.getMessage());
        }

        System.out.println("=== Fin de signerMinute ===");

        return "verificateur/liste_minutes";
    }


    @GetMapping("/minutes")
    public String getAllMinutes(Model model) {
        // Appel à ta méthode de consommation pour récupérer toutes les minutes
        List<MinuteDTO> minutes = sifConsumer.getAllMinutes();

        // Ajouter la liste des minutes au modèle
        model.addAttribute("minutes", minutes);

        // Retourner le nom de la vue Thymeleaf (la page HTML que tu veux afficher)
        return "collateur/list";
        // minutes.html sera la page Thymeleaf
    }
    @PostMapping("/collationner-minute")
    public String collationnerMinute(
            @RequestParam String datinsc,
            @RequestParam String tytptitre,
            @RequestParam String vrefus,
            @RequestParam String num,
            @RequestParam String numero,
            @RequestParam String direction,
            @RequestParam String nss, // On le récupère en String
            Model model) {

        try {
            System.out.println("Timestamp nss reçu : " + nss); // ex : 905727600000

            // ✅ Conversion du timestamp en Date
            long timestamp = Long.parseLong(nss);
            Date nssDate = new Date(timestamp);

            System.out.println("nss converti en Date : " + nssDate);

            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> minuteData = new HashMap<>();
            minuteData.put("datinsc", datinsc);
            minuteData.put("tytptitre", tytptitre);
            minuteData.put("vrefus", vrefus);
            minuteData.put("num", num);
            minuteData.put("numero", numero);
            minuteData.put("direction", direction);
            minuteData.put("nss", nssDate); // ou nssDate.toString() si FastAPI veut une chaîne

            Map<String, Object> payload = new HashMap<>();
            payload.put("minute_data", minuteData);

            String jsonPayload = mapper.writeValueAsString(payload);
            System.out.println("JSON envoyé à FastAPI : " + jsonPayload);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(jsonPayload, headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    FASTAPI_URL,
                    HttpMethod.POST,
                    request,
                    new ParameterizedTypeReference<>() {}
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();

                Object mongoIdObj = body.get("mongo_id");
                Object hashvalueObj = body.get("hashvalue");  // Récupérer la hashvalue

                if (mongoIdObj != null && !mongoIdObj.toString().isEmpty()) {
                    // Tu peux aussi passer hashvalue dans le model si tu veux l'afficher
                    model.addAttribute("hashvalue", hashvalueObj);

                    // Redirection vers la page de consultation avec mongo_id
                    return "redirect:/collateur/consulter-minute/" + mongoIdObj;
                } else {
                    model.addAttribute("message", "Réponse FastAPI invalide : mongo_id vide");
                }
            } else {
                model.addAttribute("message", "Erreur FastAPI");
                model.addAttribute("details", response.getBody());
            }
        } catch (Exception e) {
            model.addAttribute("message", "Erreur appel FastAPI");
            model.addAttribute("details", e.getMessage());
        }

        return "collateur/list"; // fallback en cas d'erreur
    }

    @GetMapping("/consulter-minute/{mongoId}")
    public String afficherMinute(@PathVariable String mongoId, Model model) {
        model.addAttribute("mongoId", mongoId);
        return "collateur/consulter-minute";  // fichier consulter-minute.html dans templates/collateur
    }

    // Méthode qui sert le PDF directement
    @GetMapping("/minutes/pdf/{mongoId}")
    public void consulterMinutePdf(@PathVariable String mongoId, HttpServletResponse response) {
        String fastApiUrl = "http://localhost:8000/minutes/pdf/" + mongoId;
        try {
            ResponseEntity<byte[]> pdfResponse = restTemplate.getForEntity(fastApiUrl, byte[].class);

            if (pdfResponse.getStatusCode() == HttpStatus.OK && pdfResponse.getBody() != null) {
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "inline; filename=minute.pdf");
                response.getOutputStream().write(pdfResponse.getBody());
            } else {
                response.sendError(HttpStatus.NOT_FOUND.value(), "PDF non trouvé.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendError(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erreur lors de la récupération du PDF.");
            } catch (IOException ignored) {}
        }
    }



}