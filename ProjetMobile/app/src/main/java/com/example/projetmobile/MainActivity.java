package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.data.DataStore;
import com.example.projetmobile.data.DatabaseHelper;
import com.example.projetmobile.model.Product;
import com.example.projetmobile.model.User;

import java.util.ArrayList;

/**
 * Réalisé par : Salma Bourkoukou — Groupe 12
 * F3 : Catalogue des produits (recherche + filtre par catégorie).
 *  - clic sur un produit  -> ProductDetailActivity (identifiant du produit)
 *  - bouton "Panier"      -> CartActivity
 *  - "Mes commandes"      -> OrdersActivity
 *  - "Déconnexion"        -> LoginActivity (après confirmation)
 */
public class MainActivity extends AppCompatActivity {

    private final ArrayList<Product> produitsAffiches = new ArrayList<>();
    private ArrayAdapter<Product> adapter;

    private EditText edtRecherche;
    private Spinner spinnerCategorie;
    private TextView txtResultats;
    private Button btnPanier;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        // Identifiant transmis par LoginActivity
        int userId = getIntent().getIntExtra("userId", -1);
        User user = databaseHelper.getUtilisateur(userId);

        TextView txtBienvenue = findViewById(R.id.txtBienvenue);
        edtRecherche = findViewById(R.id.edtRecherche);
        Button btnRechercher = findViewById(R.id.btnRechercher);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        txtResultats = findViewById(R.id.txtResultats);
        ListView listProduits = findViewById(R.id.listProduits);
        btnPanier = findViewById(R.id.btnPanier);
        Button btnCommandes = findViewById(R.id.btnCommandes);
        Button btnDeconnexion = findViewById(R.id.btnDeconnexion);

        if (user != null) {
            txtBienvenue.setText("Bonjour " + user.getPrenom() + " !");
        }

        // ===== Spinner des catégories =====
        ArrayAdapter<String> adapterCategories = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, DataStore.CATEGORIES);
        adapterCategories.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorie.setAdapter(adapterCategories);

        spinnerCategorie.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtrer();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // ===== Liste des produits : ArrayAdapter + layout personnalisé (getView) =====
        adapter = new ArrayAdapter<Product>(this, R.layout.item_product, R.id.txtNomProduit, produitsAffiches) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent); // remplit txtNomProduit
                Product p = produitsAffiches.get(position);

                ImageView img = ligne.findViewById(R.id.imgProduit);
                TextView txtCategorie = ligne.findViewById(R.id.txtCategorieProduit);
                TextView txtPrix = ligne.findViewById(R.id.txtPrixProduit);
                TextView txtRemise = ligne.findViewById(R.id.txtRemise);

                img.setImageResource(p.getImage());
                txtCategorie.setText(p.getCategorie());
                txtPrix.setText(DataStore.prix(p.getPrix()));

                if (p.enPromo()) {
                    txtRemise.setText("-" + p.getRemise() + "%");
                    txtRemise.setVisibility(View.VISIBLE);
                } else {
                    txtRemise.setVisibility(View.GONE);
                }
                return ligne;
            }
        };
        listProduits.setAdapter(adapter);

        listProduits.setOnItemClickListener((parent, view, position, id) -> {
            Product p = produitsAffiches.get(position);
            Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
            intent.putExtra("productId", p.getId());
            startActivity(intent);
        });

        // ===== Recherche =====
        btnRechercher.setOnClickListener(v -> filtrer());

        // ===== Navigation =====
        btnPanier.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CartActivity.class)));

        btnCommandes.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, OrdersActivity.class)));

        // Boîte de dialogue de confirmation avant la déconnexion
        btnDeconnexion.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Déconnexion")
                        .setMessage("Voulez-vous vraiment vous déconnecter ?")
                        .setPositiveButton("Oui", (dialog, which) -> {
                            DataStore.deconnecter();
                            startActivity(new Intent(MainActivity.this, LoginActivity.class));
                            finishAffinity(); // ferme toutes les activités de la pile
                        })
                        .setNegativeButton("Annuler", null)
                        .show());

        filtrer();
        majBoutonPanier();
    }

    /**
     * Cycle de vie : onRestart() est appelée quand on revient sur cet écran
     * (ex : retour depuis le détail ou le panier) -> on met à jour le nombre d'articles.
     */
    @Override
    protected void onRestart() {
        super.onRestart();
        majBoutonPanier();
    }

    private void filtrer() {
        String texte = edtRecherche.getText().toString();
        String categorie = spinnerCategorie.getSelectedItem().toString();

        produitsAffiches.clear();
        produitsAffiches.addAll(DataStore.rechercher(texte, categorie));
        adapter.notifyDataSetChanged();

        txtResultats.setText(produitsAffiches.size() + " produit(s)");
    }

    private void majBoutonPanier() {
        int n = databaseHelper.nombreArticles(DataStore.utilisateurConnecte); // SUM(quantite) dans SQLite
        btnPanier.setText("Panier (" + n + ")");
    }

    // Libérer la connexion à la base quand l'écran est détruit
    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
