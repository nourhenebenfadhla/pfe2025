package com.example.pfe2.entity;



import com.fasterxml.jackson.annotation.JsonProperty;

public class Inscription {

    @JsonProperty("titre")
    private String titre;

    @JsonProperty("url_pdf")
    private String urlPdf;

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getUrlPdf() {
        return urlPdf;
    }

    public void setUrlPdf(String urlPdf) {
        this.urlPdf = urlPdf;
    }
}
