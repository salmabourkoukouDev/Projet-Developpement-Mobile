package com.example.projetmobile.model;
// Réalisé par : Salma Bourkoukou — Groupe 12
/**
 * Une ligne du panier : un produit + une quantité.
 */
public class CartItem {

    private Product produit;
    private int quantite;

    public CartItem(Product produit, int quantite) {
        this.produit = produit;
        this.quantite = quantite;
    }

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
