package com.example.projetmobile.model;

/**
 * Une ligne du panier : un produit + une quantité.
 * id = identifiant de la ligne dans la table SQLite "panier".
 *
 * Réalisé par : Salma Bourkoukou — Groupe 12
 */
public class CartItem {

    private long id;
    private Product produit;
    private int quantite;

    public CartItem(long id, Product produit, int quantite) {
        this.id = id;
        this.produit = produit;
        this.quantite = quantite;
    }

    public long getId() { return id; }
    public Product getProduit() { return produit; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getSousTotal() {
        return produit.getPrix() * quantite;
    }

    @Override
    public String toString() {
        return produit.getNom();
    }
}
