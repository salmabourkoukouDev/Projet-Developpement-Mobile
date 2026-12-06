package com.example.projetmobile.model;
// Réalisé par : Salma Bourkoukou — Groupe 12
/**
 * Un utilisateur de l'application (créé par RegisterActivity).
 */
public class User {

    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String motDePasse;

    public User(int id, String nom, String prenom, String email, String telephone, String motDePasse) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public String getMotDePasse() { return motDePasse; }
}
