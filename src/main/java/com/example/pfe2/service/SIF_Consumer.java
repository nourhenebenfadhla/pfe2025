package com.example.pfe2.service;

import com.example.pfe2.controller.RedactionController;
import com.example.pfe2.dto.MinuteDTO;
import com.example.pfe2.entity.CompteSIF;
import com.example.pfe2.entity.Minute;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class SIF_Consumer {

    @Autowired
    private final PasswordEncoder passwordEncoder;
    private final RestTemplate restTemplate;

    @Autowired
    public SIF_Consumer(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.restTemplate = new RestTemplate();

    }

    public String ajouterCompteSIF(CompteSIF compte) {
        try {
            // Chiffrer le mot de passe
            String motDePasseCrypte = passwordEncoder.encode(compte.getMotDePasse());
            compte.setMotDePasse(motDePasseCrypte);

            // Préparer la requête
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<CompteSIF> requestEntity = new HttpEntity<>(compte, headers);

            // Envoyer la requête à l'API Python
            String apiUrl = "http://localhost:5000/api/sif/ajouter";
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, requestEntity, Map.class);

            // Gérer la réponse
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return (String) response.getBody().get("message");
            } else {
                return "Erreur lors de l’ajout du compte.";
            }

        } catch (HttpClientErrorException.Conflict e) {
            return "Le compte existe déjà.";
        } catch (Exception e) {
            return "Erreur API : " + e.getMessage();
        }
    }

    private static final String API_URL = "http://localhost:5000/retrieve-minutes";
    private static final String DATE_FORMAT = "dd-MM-yyyy";

    public List<Minute> listeMinute(String employeeId, String dateStr) {
        // Utilisation de DateTimeFormatter pour la validation de la date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);

        try {
            // Vérifier que la date est valide
            if (dateStr == null || dateStr.isEmpty()) {
                throw new IllegalArgumentException("La date ne peut pas être vide");
            }

            // Essayer de convertir la chaîne en LocalDate
            LocalDate date = LocalDate.parse(dateStr, formatter);

            // Créer les paramètres de la requête
            Map<String, String> params = new HashMap<>();
            params.put("employeeId", employeeId);
            params.put("date", date.toString());

            // Envoyer la requête à l'API Python
            ResponseEntity<List<Minute>> response = restTemplate.exchange(
                    API_URL,
                    HttpMethod.POST,
                    new HttpEntity<>(params),
                    new ParameterizedTypeReference<List<Minute>>() {}
            );

            return response.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();  // Retourner une liste vide en cas d'erreur
        }
    }

    public List<MinuteDTO> getAllMinutes() {
        String url = "http://localhost:5000/get-all-minutes";
        ResponseEntity<MinuteDTO[]> response = restTemplate.getForEntity(url, MinuteDTO[].class);
        return Arrays.asList(Objects.requireNonNull(response.getBody()));
    }

    public String generatePfxCertificate(String password, String username) {
        String url = "http://localhost:5000/api/pfx/generate";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("password", password);
        requestBody.put("username", username);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestBody, String.class);
            return response.getBody(); // expected: "SUCCESS", "ALREADY_EXISTS", or "ERROR"
        } catch (RestClientException e) {
            return "ERROR";
        }
    }

    public List<String> getExistingCertificates(String username) {
        String url = "http://localhost:5000/api/pfx/list?username=" + username;
        try {
            ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);
            return response.getBody();
        } catch (RestClientException e) {
            return List.of();
        }
    }
    private static final String FLASK_API_URL = "http://localhost:5000/api/minute/collationner";

    public String collationnerMinute(String username, String password, MinuteDTO minuteDTO) {
        // Préparation des en-têtes HTTP
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Construction du corps de la requête
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("username", username);
        requestBody.put("password", password);
        requestBody.put("minute", minuteDTO);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        // Envoi de la requête POST
        ResponseEntity<String> response = restTemplate.postForEntity(FLASK_API_URL, requestEntity, String.class);

        // Traitement de la réponse
        if (response.getStatusCode() == HttpStatus.OK) {
            return response.getBody(); // Contient le message de succès et le chemin du PDF
        } else {
            throw new RuntimeException("Erreur lors de la collation de la minute : " + response.getStatusCode());
        }
    }
    public Resource loadFileAsResource(String filename) {
        try {
            Path filePath = Paths.get("upload-dir").resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("File not found or not readable");
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File path is invalid", ex);
        }
    }
}
