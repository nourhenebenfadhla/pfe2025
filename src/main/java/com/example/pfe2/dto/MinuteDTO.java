package com.example.pfe2.dto;

import com.example.pfe2.entity.Minute;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class MinuteDTO {
    private Long coddemins;
    private int numerodit;
    private String tytptitre;
    private LocalDate datinsc;
    private String resultat;
    private String vrefus;
    private String statut;
    private String num;
    private String direction;
    private String numero;
    private Date nss;

    public Long getCoddemins() {
        return coddemins;
    }

    public void setCoddemins(Long coddemins) {
        this.coddemins = coddemins;
    }

    public int getNumerodit() {
        return numerodit;
    }

    public void setNumerodit(int numerodit) {
        this.numerodit = numerodit;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getTytptitre() {
        return tytptitre;
    }

    public void setTytptitre(String tytptitre) {
        this.tytptitre = tytptitre;
    }

    public Date getNss() {
        return nss;
    }

    public void setNss(Date nss) {
        this.nss = nss;
    }

    public LocalDate getDatinsc() {
        return datinsc;
    }

    public void setDatinsc(LocalDate datinsc) {
        this.datinsc = datinsc;
    }

    public String getResultat() {
        return resultat;
    }

    public void setResultat(String resultat) {
        this.resultat = resultat;
    }

    public String getVrefus() {
        return vrefus;
    }

    public void setVrefus(String vrefus) {
        this.vrefus = vrefus;
    }

    public String getNum() {return num;}

    public void setNum(String num) {this.num = num;}

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }
    // Constructeur sans argument



}
