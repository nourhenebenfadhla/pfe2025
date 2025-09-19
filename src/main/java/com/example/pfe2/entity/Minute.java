package com.example.pfe2.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Date;

@Entity
@Table(name = "minute")
public class Minute {

    @Id
    private Short numerodit;
    private Long coddemins;
    private String direction;


    private String tytptitre;
    private String num;
    private String numero;

    private Date datinsc;

    private String resultat;
    private Date nss;
    private String statut;
    @Lob
    @Column(columnDefinition = "TEXT")
    private String vrefus;




    @ManyToOne
    @JoinColumn(name = "employe_id")
    private Employee employee;

    // Getters et setters

    public Long getCoddemins() {
        return coddemins;
    }

    public void setCoddemins(Long coddemins) {
        this.coddemins = coddemins;
    }

    public Short getNumerodit() {
        return numerodit;
    }

    public void setNumerodit(Short numerodit) {
        this.numerodit = numerodit;
    }

    public String getTytptitre() {
        return tytptitre;
    }

    public void setTytptitre(String tytptitre) {
        this.tytptitre = tytptitre;
    }

    public Date getDatinsc() {
        return datinsc;
    }

    public void setDatinsc(Date datinsc) {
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

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public String getNum() {
        return num;
    }

    public void setNum(String num) {
        this.num = num;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Date getNss() {
        return nss;
    }

    public void setNss(Date nss) {
        this.nss = nss;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }
}
