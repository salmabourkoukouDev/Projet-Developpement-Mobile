package com.example.projetmobile.model;

import java.util.ArrayList;/**
 * Une commande validée dans CheckoutActivity.
 *
 * Réalisé par : Salma Bourkoukou — Groupe 12
 */
public class Order {

    private int id;
    private int userId;
    private String date;
    private ArrayList<String> produits; // ex : "2 x Casque Bluetooth"
    private double montant;
    private String adresse;
    private String paiement;
    private String statut;

    public Order(int id, int userId, String date, ArrayList<String> produits, double montant,
                 String adresse, String paiement, String statut) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.produits = produits;
        this.montant = montant;
        this.adresse = adresse;
        this.paiement = paiement;
        this.statut = statut;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getDate() { return date; }
    public ArrayList<String> getProduits() { return produits; }
    public double getMontant() { return montant; }
    public String getAdresse() { return adresse; }
    public String getPaiement() { return paiement; }
    public String getStatut() { return statut; }

    @Override
    public String toString() {
        return "Commande n°" + id;
    }
}
