package com.example.pfe2.entity;

public class PdfInfo {
    private String pdf_url;
    private String description;

    // Constructeur avec initialisation correcte des attributs
    public PdfInfo(String pdf_url, String description) {
        this.pdf_url = pdf_url;
        this.description = description;
    }

    public String getPdf_url() {
        return pdf_url;
    }

    public void setPdf_url(String pdf_url) {
        this.pdf_url = pdf_url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
