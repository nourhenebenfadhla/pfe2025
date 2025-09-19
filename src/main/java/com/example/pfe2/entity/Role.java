package com.example.pfe2.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;
    // Constructeur par défaut
    public Role() {
    }
    // Définition des rôles comme constantes
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_RH = "ROLE_RH";
    public static final String ROLE_VERIFICATEUR = "ROLE_VERIFICATEUR";
    public static final String ROLE_REDACTEUR = "ROLE_REDACTEUR";
    public static final String ROLE_SUPER_VERIFICATEUR = "ROLE_SUPER_VERIFICATEUR";
    public static final String ROLE_COLLATEUR = "ROLE_COLLATEUR";
    public static final String ROLE_ADMINSTRATEUR_PKI = "ROLE_ADMINSTRATEUR_PKI";
    public static final String ROLE_DIRECTEUR_REGIONAL = "ROLE_DIRECTEUR_REGIONAL";
    // Constructeur
    public Role(String name) {
        this.name = name;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
