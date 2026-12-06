package com.example.projetmobile.model;
// Réalisé par : Salma Bourkoukou — Groupe 12
/**
 * Un produit du catalogue.
 */
public class Product {

    private int id;
    private String nom;
    private String categorie;
    private double prix;
    private double prixAvant;   // ancien prix (0 = pas de promotion)
    private double note;        // note sur 5
    private int nbAvis;         // nombre d'avis
    private String description;
    private int image;          // identifiant d'une image : R.drawable.xxx

    public Product(int id, String nom, String categorie, double prix, double prixAvant,
                   double note, int nbAvis, String description, int image) {
        this.id = id;
        this.nom = nom;
        this.categorie = categorie;
        this.prix = prix;
        this.prixAvant = prixAvant;
        this.note = note;
        this.nbAvis = nbAvis;
        this.description = description;
        this.image = image;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getCategorie() { return categorie; }
    public double getPrix() { return prix; }
    public double getPrixAvant() { return prixAvant; }
    public double getNote() { return note; }
    public int getNbAvis() { return nbAvis; }
    public String getDescription() { return description; }
    public int getImage() { return image; }

    public boolean enPromo() {
        return prixAvant > prix;
    }

    /** Pourcentage de remise arrondi, ex : 20 pour -20 % */
    public int getRemise() {
        if (!enPromo()) return 0;
        return (int) Math.round((prixAvant - prix) * 100 / prixAvant);
    }

    // ArrayAdapter utilise toString() pour remplir le TextView d'une ligne
    @Override
    public String toString() {
        return nom;
    }
}
