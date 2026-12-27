package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.data.DataStore;
import com.example.projetmobile.data.DatabaseHelper;
import com.example.projetmobile.model.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * F6 : Validation de commande.
 *  - reçoit "produits" (ArrayList<String>) et "total" (double) de CartActivity
 *  - "Confirmer la commande" -> OrdersActivity (informations de la commande)
 *  - la commande est enregistrée dans la table SQLite "commande"
 * Réalisé par : Khadija Ezzaytouni — Groupe 12
 */
public class CheckoutActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        databaseHelper = new DatabaseHelper(this);

        // Données reçues du panier
        ArrayList<String> produits = getIntent().getStringArrayListExtra("produits");
        double sousTotal = getIntent().getDoubleExtra("total", 0);
        if (produits == null) produits = new ArrayList<>();

        double livraison = DataStore.fraisLivraison(sousTotal);
        double total = sousTotal + livraison;

        EditText edtNomComplet = findViewById(R.id.edtNomComplet);
        EditText edtAdresse = findViewById(R.id.edtAdresse);
        EditText edtVille = findViewById(R.id.edtVille);
        EditText edtTelephone = findViewById(R.id.edtTelephone);
        Spinner spinnerPaiement = findViewById(R.id.spinnerPaiement);
        TextView txtProduits = findViewById(R.id.txtProduits);
        TextView txtSousTotal = findViewById(R.id.txtSousTotal);
        TextView txtLivraison = findViewById(R.id.txtLivraison);
        TextView txtTotal = findViewById(R.id.txtTotal);
        Button btnAnnuler = findViewById(R.id.btnAnnuler);
        Button btnConfirmer = findViewById(R.id.btnConfirmer);

        // Pré-remplir avec les infos de l'utilisateur connecté
        User user = databaseHelper.getUtilisateur(DataStore.utilisateurConnecte);
        if (user != null) {
            edtNomComplet.setText(user.getPrenom() + " " + user.getNom());
            edtTelephone.setText(user.getTelephone());
        }

        // Spinner : mode de paiement
        String[] modes = {"Paiement à la livraison", "Carte bancaire", "Virement"};
        ArrayAdapter<String> adapterPaiement = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, modes);
        adapterPaiement.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPaiement.setAdapter(adapterPaiement);

        // Récapitulatif
        String details = "";
        for (String ligne : produits) {
            details += "• " + ligne + "\n";
        }
        txtProduits.setText(details.trim());
        txtSousTotal.setText(DataStore.prix(sousTotal));
        txtLivraison.setText(livraison == 0 ? "Gratuite" : DataStore.prix(livraison));
        txtTotal.setText(DataStore.prix(total));

        btnAnnuler.setOnClickListener(v -> finish());

        final ArrayList<String> listeProduits = produits;
        btnConfirmer.setOnClickListener(v -> {
            String nomComplet = edtNomComplet.getText().toString().trim();
            String adresse = edtAdresse.getText().toString().trim();
            String ville = edtVille.getText().toString().trim();
            String telephone = edtTelephone.getText().toString().trim();

            // ===== Validation =====
            if (nomComplet.isEmpty()) {
                edtNomComplet.setError("Champ obligatoire");
                return;
            }
            if (adresse.length() < 5) {
                edtAdresse.setError("Adresse trop courte");
                return;
            }
            if (ville.isEmpty()) {
                edtVille.setError("Champ obligatoire");
                return;
            }
            if (telephone.length() != 10 || !telephone.startsWith("0")) {
                edtTelephone.setError("10 chiffres, commence par 0");
                return;
            }
            if (listeProduits.isEmpty()) {
                Toast.makeText(this, "Aucun produit à commander", Toast.LENGTH_SHORT).show();
                return;
            }

            String paiement = spinnerPaiement.getSelectedItem().toString();
            String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(new Date());
            String adresseComplete = nomComplet + ", " + adresse + ", " + ville + " (" + telephone + ")";

            // Les produits sont enregistrés en une seule colonne texte, une ligne par produit
            String texteProduits = TextUtils.join("\n", listeProduits);

            // INSERT dans la table commande (retourne le numéro de la commande, ou -1)
            long orderId = databaseHelper.ajouterCommande(DataStore.utilisateurConnecte, date,
                    texteProduits, total, adresseComplete, paiement);
            if (orderId == -1) {
                Toast.makeText(this, "Erreur lors de l'enregistrement de la commande",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // DELETE : le panier est vidé
            databaseHelper.viderPanier(DataStore.utilisateurConnecte);

            // Informations de la commande -> OrdersActivity
            Intent intent = new Intent(CheckoutActivity.this, OrdersActivity.class);
            intent.putExtra("orderId", (int) orderId);
            intent.putExtra("montant", total);
            startActivity(intent);
            finish();
        });
    }

    // Libérer la connexion à la base quand l'écran est détruit
    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
