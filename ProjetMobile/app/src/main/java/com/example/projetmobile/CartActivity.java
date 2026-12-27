package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.data.DataStore;
import com.example.projetmobile.data.DatabaseHelper;
import com.example.projetmobile.model.CartItem;

import java.util.ArrayList;

/**
 * F5 : Gestion du panier (modifier les quantités, supprimer, calculer le total).
 *  - "Commander" -> CheckoutActivity (produits + montant total)
 *  - le panier est enregistré dans la table SQLite "panier" (CRUD complet)
 * Réalisé par : Selma Belattar — Groupe 12
 */
public class CartActivity extends AppCompatActivity {

    private final ArrayList<CartItem> panier = new ArrayList<>();
    private DatabaseHelper databaseHelper;
    private int userId;
    private ArrayAdapter<CartItem> adapter;

    private ListView listPanier;
    private TextView txtPanierVide;
    private TextView txtLivraisonInfo;
    private TextView txtNbArticles;
    private TextView txtTotal;
    private Button btnCommander;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        listPanier = findViewById(R.id.listPanier);
        txtPanierVide = findViewById(R.id.txtPanierVide);
        txtLivraisonInfo = findViewById(R.id.txtLivraisonInfo);
        txtNbArticles = findViewById(R.id.txtNbArticles);
        txtTotal = findViewById(R.id.txtTotal);
        btnCommander = findViewById(R.id.btnCommander);
        Button btnContinuer = findViewById(R.id.btnContinuer);

        databaseHelper = new DatabaseHelper(this);
        userId = DataStore.utilisateurConnecte;

        // ArrayAdapter avec un layout de ligne personnalisé : on redéfinit getView()
        adapter = new ArrayAdapter<CartItem>(this, R.layout.item_cart, R.id.txtNomProduit, panier) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent);
                CartItem item = panier.get(position);

                ImageView img = ligne.findViewById(R.id.imgProduit);
                TextView txtPrixUnitaire = ligne.findViewById(R.id.txtPrixUnitaire);
                TextView txtSousTotal = ligne.findViewById(R.id.txtSousTotal);
                TextView txtQuantite = ligne.findViewById(R.id.txtQuantite);
                Button btnMoins = ligne.findViewById(R.id.btnMoins);
                Button btnPlus = ligne.findViewById(R.id.btnPlus);
                Button btnSupprimer = ligne.findViewById(R.id.btnSupprimer);

                img.setImageResource(item.getProduit().getImage());
                txtPrixUnitaire.setText("Prix unitaire : " + DataStore.prix(item.getProduit().getPrix()));
                txtSousTotal.setText(DataStore.prix(item.getSousTotal()));
                txtQuantite.setText(String.valueOf(item.getQuantite()));

                btnMoins.setOnClickListener(v -> {
                    if (item.getQuantite() > 1) {
                        databaseHelper.modifierQuantite(item.getId(), item.getQuantite() - 1); // UPDATE
                        rafraichir();
                    }
                });

                btnPlus.setOnClickListener(v -> {
                    if (item.getQuantite() < 10) {
                        databaseHelper.modifierQuantite(item.getId(), item.getQuantite() + 1); // UPDATE
                        rafraichir();
                    }
                });

                // Confirmation avant la suppression (AlertDialog), puis DELETE
                btnSupprimer.setOnClickListener(v ->
                        new AlertDialog.Builder(CartActivity.this)
                                .setTitle("Confirmation")
                                .setMessage("Retirer " + item.getProduit().getNom() + " du panier ?")
                                .setPositiveButton("Supprimer", (dialog, which) -> {
                                    databaseHelper.supprimerDuPanier(item.getId());
                                    rafraichir();
                                    Toast.makeText(CartActivity.this, item.getProduit().getNom() + " supprimé",
                                            Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton("Non", null)
                                .show());

                return ligne;
            }
        };
        listPanier.setAdapter(adapter);

        btnContinuer.setOnClickListener(v -> finish());

        btnCommander.setOnClickListener(v -> {
            if (panier.isEmpty()) {
                Toast.makeText(this, "Votre panier est vide", Toast.LENGTH_SHORT).show();
                return;
            }

            // Produits sous forme de texte, ex : "2 x Casque Bluetooth — 698,00 DH"
            ArrayList<String> produits = new ArrayList<>();
            for (CartItem item : panier) {
                produits.add(item.getQuantite() + " x " + item.getProduit().getNom()
                        + " — " + DataStore.prix(item.getSousTotal()));
            }

            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            intent.putStringArrayListExtra("produits", produits);
            intent.putExtra("total", calculerTotal());
            startActivity(intent);
        });

        rafraichir();
    }

    // Retour depuis CheckoutActivity : le panier a pu être vidé
    @Override
    protected void onRestart() {
        super.onRestart();
        rafraichir();
    }

    /**
     * Relit le panier dans SQLite (SELECT) après chaque modification,
     * puis met à jour la liste, le total et l'affichage "panier vide".
     */
    private void rafraichir() {
        panier.clear();
        panier.addAll(databaseHelper.getPanier(userId));
        adapter.notifyDataSetChanged();

        boolean vide = panier.isEmpty();
        listPanier.setVisibility(vide ? View.GONE : View.VISIBLE);
        txtPanierVide.setVisibility(vide ? View.VISIBLE : View.GONE);
        btnCommander.setEnabled(!vide);

        double total = calculerTotal();
        txtNbArticles.setText(databaseHelper.nombreArticles(userId) + " article(s)");
        txtTotal.setText(DataStore.prix(total));

        double reste = DataStore.LIVRAISON_GRATUITE_DES - total;
        if (reste > 0) {
            txtLivraisonInfo.setText("Plus que " + DataStore.prix(reste) + " pour la livraison gratuite");
        } else {
            txtLivraisonInfo.setText("Livraison gratuite !");
        }
    }

    private double calculerTotal() {
        double total = 0;
        for (CartItem item : panier) {
            total += item.getSousTotal();
        }
        return total;
    }

    // Libérer la connexion à la base quand l'écran est détruit
    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
