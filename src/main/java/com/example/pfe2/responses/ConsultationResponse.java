package com.example.pfe2.responses;

import com.example.pfe2.entity.Inscription;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ConsultationResponse {

    @JsonProperty("page_garde_url")
    private String pageGardeUrl;

    @JsonProperty("inscriptions")
    private List<Inscription> inscriptions;

    public String getPageGardeUrl() {
        return pageGardeUrl;
    }

    public void setPageGardeUrl(String pageGardeUrl) {
        this.pageGardeUrl = pageGardeUrl;
    }

    public List<Inscription> getInscriptions() {
        return inscriptions;
    }

    public void setInscriptions(List<Inscription> inscriptions) {
        this.inscriptions = inscriptions;
    }
}
