package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.data.DataStore;
import com.example.projetmobile.model.Order;

import java.util.ArrayList;

/**
 * F7 : Historique des commandes.
 *  - peut recevoir "orderId" et "montant" de CheckoutActivity (nouvelle commande)
 *  - liste affichée avec simple_list_item_2 + getView() 
 * Réalisé par : Khadija Ezzaytouni — Groupe 12
 */
public class OrdersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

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

        ArrayList<Order> commandes = DataStore.getCommandes(DataStore.utilisateurConnecte);

        if (commandes.isEmpty()) {
            listCommandes.setVisibility(View.GONE);
            txtAucuneCommande.setVisibility(View.VISIBLE);
        }

        // text1 : "Commande n°1001" (toString), text2 : date, montant et statut
        ArrayAdapter<Order> adapter = new ArrayAdapter<Order>(this,
                android.R.layout.simple_list_item_2, android.R.id.text1, commandes) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent);
                Order o = commandes.get(position);
                TextView text2 = ligne.findViewById(android.R.id.text2);
                text2.setText(o.getDate() + "  •  " + DataStore.prix(o.getMontant())
                        + "  •  " + o.getStatut());
                return ligne;
            }
        };
        listCommandes.setAdapter(adapter);

        // Détail d'une commande au clic
        listCommandes.setOnItemClickListener((parent, view, position, id) -> {
            Order o = commandes.get(position);
            String details = "Commande n°" + o.getId() + "\n";
            for (String p : o.getProduits()) {
                details += "• " + p + "\n";
            }
            details += "Paiement : " + o.getPaiement();
            Toast.makeText(this, details, Toast.LENGTH_LONG).show();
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
}
