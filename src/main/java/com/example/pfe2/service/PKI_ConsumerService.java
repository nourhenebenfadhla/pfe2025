package com.example.pfe2.service;

import com.example.pfe2.dto.CSRRequestDTO;
import com.example.pfe2.entity.CertificationRequest;
import com.example.pfe2.repository.CertificationRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class PKI_ConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(PKI_ConsumerService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CertificationRequestRepository certificationRequestRepository;

    private static final String PYTHON_API_URL = "http://localhost:5000/generate-csr";

    public Map<String, String> generateCSR(Map<String, String> csrInfo) {
        String email = csrInfo.get("emailAddress");
        String username = getAuthenticatedUsername();

        // Vérifier si l'utilisateur a déjà un CSR
        if (certificationRequestRepository.existsByUsername(username)) {
            return Map.of("error", "Vous avez déjà créé une demande de certification.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(csrInfo, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    PYTHON_API_URL, HttpMethod.POST, entity, Map.class);

            // Vérifier le code de statut HTTP 201 (création réussie)
            if (response.getStatusCode() == HttpStatus.CREATED) {
                // Vérification que la réponse contient un message de succès
                if (response.getBody() != null && response.getBody().containsKey("success")) {
                    CertificationRequest newRequest = new CertificationRequest();
                    newRequest.setUsername(username);
                    newRequest.setEmailAddress(email);
                    newRequest.setCommonName(csrInfo.get("commonName"));
                    newRequest.setPassword(csrInfo.get("password"));
                    newRequest.setPasswordRequest(csrInfo.get("passwordRequest"));
                    newRequest.setState("en attente");
                    certificationRequestRepository.save(newRequest);

                    return Map.of("message", "La demande de certification a été générée avec succès.");
                } else {
                    return Map.of("error", "La demande de certification n'a pas pu être générée.");
                }
            } else {
                return Map.of("error", "Erreur lors de la génération du CSR.");
            }

        } catch (Exception e) {
            logger.error("Erreur lors de la génération du CSR: ", e);
            return Map.of("error", "Erreur lors de la génération du CSR.");
        }
    }

    // Méthode pour obtenir le nom d'utilisateur authentifié
    private String getAuthenticatedUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

    // Nouvelle méthode pour récupérer les données de l'utilisateur
    public Map<String, String> getUserData(String emailAddress) {
        // Vérifie si l'email est null ou vide
        if (emailAddress == null || emailAddress.isEmpty()) {
            return Map.of("error", "L'adresse e-mail est obligatoire");
        }


        return Map.of(
                "commonName", "Nom de l'utilisateur",
                "emailAddress", "emailAddress",
                "status", "actif"
        );
    }
    // Permet à l'utilisateur connecté de voir les infos de sa CSR
    public Map<String, String> getCSRDataForUser() {
        String username = getAuthenticatedUsername();
        String email = getAuthenticatedUsername();  // Récupère l'email de l'utilisateur authentifié

        // Vérifier que l'email est bien récupéré
        if (email == null) {
            return Map.of("error", "L'adresse e-mail de l'utilisateur est introuvable.");
        }

        // Récupère les informations du CSR pour l'utilisateur
        return certificationRequestRepository.findByUsername(username)
                .map(csr -> Map.of(
                        "username", csr.getUsername(),
                        "emailAddress", csr.getEmailAddress(),
                        "commonName", csr.getCommonName(),
                        "status", csr.getState()
                ))
                .orElse(Map.of("error", "Aucune demande de certification trouvée pour cet utilisateur."));
    }
    //  de voir les infos de sa CSR de tous les utilisteurs
    public List<Map<String, Object>> getCertificatesByState(String state) {
        String url = "http://localhost:5000/list-certificates?state=" + state;

        try {
            ResponseEntity<List> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    List.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            } else {
                logger.error("Erreur lors de la récupération des certificats : statut {}", response.getStatusCode());
                return List.of();
            }

        } catch (Exception e) {
            logger.error("Erreur lors de l'appel à l'API Python : ", e);
            return List.of();
        }
    }
    public void updateCsrStatus(String username, String state) {
        String url = "http://localhost:5000/update-csr-status";

        CertificationRequest request = new CertificationRequest();
        request.setUsername(username);
        request.setState(state);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CertificationRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            System.out.println("✅ Réponse Python : " + response.getBody());
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'appel à l'API Python : " + e.getMessage());
        }
    }

}
