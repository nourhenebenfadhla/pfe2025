package com.example.pfe2.controller;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class PdfProxyController {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/directeur/pdf/page-garde")
    public ResponseEntity<Resource> getPageGarde() {
        String pdfUrl = "http://192.168.0.217:8000/minutes/non-signee/minute_non_signee.pdf";

        ResponseEntity<byte[]> response = restTemplate.getForEntity(pdfUrl, byte[].class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            byte[] pdfBytes = response.getBody();

            ByteArrayResource resource = new ByteArrayResource(pdfBytes);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentLength(pdfBytes.length);
            headers.setContentDisposition(ContentDisposition.inline().filename("page_garde.pdf").build());

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}