package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.data.DataStore;
import com.example.projetmobile.data.DatabaseHelper;
import com.example.projetmobile.model.Product;

/**
 * F4 : Détails d'un produit.
 *  - reçoit "productId" de MainActivity
 *  - "Ajouter au panier" puis "Panier" -> CartActivity (panier enregistré dans SQLite)
 * Réalisé par : Selma Belattar — Groupe 12
 */
public class ProductDetailActivity extends AppCompatActivity {

    private int quantite = 1;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        databaseHelper = new DatabaseHelper(this);

        int productId = getIntent().getIntExtra("productId", -1);
        Product produit = DataStore.getProduit(productId);

        if (produit == null) {
            Toast.makeText(this, "Produit introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView imgProduit = findViewById(R.id.imgProduit);
        TextView txtRemise = findViewById(R.id.txtRemise);
        TextView txtCategorie = findViewById(R.id.txtCategorie);
        TextView txtNom = findViewById(R.id.txtNom);
        TextView txtPrix = findViewById(R.id.txtPrix);
        TextView txtPrixAvant = findViewById(R.id.txtPrixAvant);
        TextView txtDescription = findViewById(R.id.txtDescription);
        TextView txtQuantite = findViewById(R.id.txtQuantite);
        Button btnMoins = findViewById(R.id.btnMoins);
        Button btnPlus = findViewById(R.id.btnPlus);
        Button btnAjouter = findViewById(R.id.btnAjouter);
        Button btnVoirPanier = findViewById(R.id.btnVoirPanier);
        Button btnRetour = findViewById(R.id.btnRetour);

        imgProduit.setImageResource(produit.getImage());
        txtCategorie.setText(produit.getCategorie());
        txtNom.setText(produit.getNom());
        txtPrix.setText(DataStore.prix(produit.getPrix()));
        txtDescription.setText(produit.getDescription());

        if (produit.enPromo()) {
            txtRemise.setText("-" + produit.getRemise() + "%");
            txtPrixAvant.setText("Au lieu de " + DataStore.prix(produit.getPrixAvant()));
        } else {
            txtRemise.setVisibility(View.GONE);
            txtPrixAvant.setVisibility(View.GONE);
        }

        btnMoins.setOnClickListener(v -> {
            if (quantite > 1) {
                quantite--;
                txtQuantite.setText(String.valueOf(quantite));
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (quantite < 10) {
                quantite++;
                txtQuantite.setText(String.valueOf(quantite));
            } else {
                Toast.makeText(this, "Maximum 10 par produit", Toast.LENGTH_SHORT).show();
            }
        });

        btnAjouter.setOnClickListener(v -> {
            // INSERT (ou UPDATE de la quantité) dans la table panier
            databaseHelper.ajouterAuPanier(DataStore.utilisateurConnecte, produit.getId(), quantite);
            Toast.makeText(this, quantite + " x " + produit.getNom() + " ajouté(s) au panier",
                    Toast.LENGTH_SHORT).show();
            quantite = 1;
            txtQuantite.setText("1");
        });

        btnVoirPanier.setOnClickListener(v ->
                startActivity(new Intent(ProductDetailActivity.this, CartActivity.class)));

        btnRetour.setOnClickListener(v -> finish());
    }

    // Libérer la connexion à la base quand l'écran est détruit
    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
