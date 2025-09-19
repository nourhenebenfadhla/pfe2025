package com.example.pfe2.responses;

public class PdfInfo {
    private String description;
    private String pdf_url;

    // constructeur vide obligatoire pour Jackson
    public PdfInfo() {}

    // constructeur avec params
    public PdfInfo(String description, String pdf_url) {
        this.description = description;
        this.pdf_url = pdf_url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPdf_url() {
        return pdf_url;
    }

    public void setPdf_url(String pdf_url) {
        this.pdf_url = pdf_url;
    }
}
