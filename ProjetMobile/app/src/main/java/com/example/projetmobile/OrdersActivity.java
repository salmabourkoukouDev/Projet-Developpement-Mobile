package com.example.projetmobile;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.data.DataStore;
import com.example.projetmobile.data.DatabaseHelper;

/**
 * F7 : Historique des commandes.
 *  - peut recevoir "orderId" et "montant" de CheckoutActivity (nouvelle commande)
 *  - commandes lues dans la table SQLite "commande"
 *  - liste affichée avec SimpleCursorAdapter + simple_list_item_2
 * Réalisé par : Khadija Ezzaytouni — Groupe 12
 */
public class OrdersActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        databaseHelper = new DatabaseHelper(this);

        TextView txtConfirmation = findViewById(R.id.txtConfirmation);
        TextView txtAucuneCommande = findViewById(R.id.txtAucuneCommande);
        ListView listCommandes = findViewById(R.id.listCommandes);
        Button btnRetourCatalogue = findViewById(R.id.btnRetourCatalogue);

        // Informations transmises par CheckoutActivity
        int orderId = getIntent().getIntExtra("orderId", -1);
        if (orderId != -1) {
            double montant = getIntent().getDoubleExtra("montant", 0);
            txtConfirmation.setText("✓ Commande n°" + orderId + " confirmée — "
                    + DataStore.prix(montant));
            txtConfirmation.setVisibility(View.VISIBLE);
        }

        // SELECT : Cursor -> SimpleCursorAdapter -> ListView
        Cursor cursor = databaseHelper.afficherCommandes(DataStore.utilisateurConnecte);

        if (cursor.getCount() == 0) {
            listCommandes.setVisibility(View.GONE);
            txtAucuneCommande.setVisibility(View.VISIBLE);
        }

        // from : colonnes du Cursor ; to : TextView de simple_list_item_2
        String[] from = {"titre", "details"};
        int[] to = {android.R.id.text1, android.R.id.text2};

        adapter = new SimpleCursorAdapter(this,
                android.R.layout.simple_list_item_2, cursor, from, to, 0);
        listCommandes.setAdapter(adapter);

        // Détail d'une commande au clic (le Cursor appartient à l'adaptateur : on ne le ferme pas ici)
        listCommandes.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            String produits = c.getString(c.getColumnIndexOrThrow("produits"));
            double montant = c.getDouble(c.getColumnIndexOrThrow("montant"));
            String paiement = c.getString(c.getColumnIndexOrThrow("paiement"));
            String adresse = c.getString(c.getColumnIndexOrThrow("adresse"));
            String statut = c.getString(c.getColumnIndexOrThrow("statut"));

            new AlertDialog.Builder(this)
                    .setTitle("Commande n°" + id)
                    .setMessage(produits
                            + "\n\nTotal : " + DataStore.prix(montant)
                            + "\nPaiement : " + paiement
                            + "\nStatut : " + statut
                            + "\n\nLivraison :\n" + adresse)
                    .setPositiveButton("Fermer", null)
                    .show();
        });

        // Revenir au catalogue (MainActivity est déjà dans la pile)
        btnRetourCatalogue.setOnClickListener(v -> {
            Intent intent = new Intent(OrdersActivity.this, MainActivity.class);
            intent.putExtra("userId", DataStore.utilisateurConnecte);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    // Libérer les ressources : fermer le Cursor (changeCursor(null)) et la base
    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
