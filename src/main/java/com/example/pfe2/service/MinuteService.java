package com.example.pfe2.service;

import com.example.pfe2.dto.MinuteDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class MinuteService {

    private final RestTemplate restTemplate;

    @Autowired
    public MinuteService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<MinuteDTO> recupererMinutes(Long employeeId, String date) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("employeeId", employeeId);
        payload.put("date", date);

        try {
            ResponseEntity<MinuteDTO[]> response = restTemplate.postForEntity(
                    "http://localhost:5000/retrieve-minutes",
                    payload,
                    MinuteDTO[].class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return Arrays.asList(response.getBody());
            } else {
                return Collections.emptyList();
            }

        } catch (Exception e) {
            // Log l’erreur si besoin
            throw new RuntimeException("Erreur lors de la récupération des minutes depuis l'API Python", e);
        }
    }
    public String signerMinute(String numeroDit) {
        String url = "http://localhost:5000/sign-minute";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> payload = new HashMap<>();
        payload.put("numerodit", numeroDit);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                return "Minute signée avec succès";
            } else {
                return "Erreur lors de la signature : " + response.getBody();
            }
        } catch (Exception e) {
            return "Erreur lors de la communication avec l'API : " + e.getMessage();
        }
    }

}

