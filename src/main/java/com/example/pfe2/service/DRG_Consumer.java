package com.example.pfe2.service;

import com.example.pfe2.entity.ConsultationRequest;
import com.example.pfe2.responses.ConsultationResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class DRG_Consumer {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public ConsultationResponse getInscriptionByTitre(ConsultationRequest request) {
        request.setDirection(request.getDirection().toLowerCase());
        String url = "http://localhost:8000/consultation_titre";

        try {
            // Appel l’API et récupère la réponse brute JSON en String
            ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, request, String.class);
            String jsonResponse = responseEntity.getBody();

            System.out.println("Réponse JSON brute reçue du FastAPI: " + jsonResponse);

            // Convertit la réponse JSON en objet ConsultationResponse
            ConsultationResponse response = mapper.readValue(jsonResponse, ConsultationResponse.class);
            return response;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
