package com.example.projetmobile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.data.DataStore;
import com.example.projetmobile.data.DatabaseHelper;
import com.example.projetmobile.model.User;

/**
 * F2 : Authentification (activité de lancement).
 *  - "Créer un compte"  -> RegisterActivity (aucune donnée)
 *  - "Se connecter"     -> MainActivity (identifiant de l'utilisateur)
 * Réalisé par : Widad Ait Issa — Groupe 12, ShopEasy
 */
public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    // "Se souvenir de moi" : garde l'email tant que l'application est ouverte
    private static String emailMemorise = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Base SQLite (créée au premier lancement, avec le compte de démonstration)
        databaseHelper = new DatabaseHelper(this);

        EditText edtEmail = findViewById(R.id.edtEmail);
        EditText edtPassword = findViewById(R.id.edtPassword);
        CheckBox checkRemember = findViewById(R.id.checkRemember);
        TextView txtForgot = findViewById(R.id.txtForgot);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView txtInscription = findViewById(R.id.txtInscription);

        // Email transmis par RegisterActivity après l'inscription
        String emailInscrit = getIntent().getStringExtra("email");
        if (emailInscrit != null) {
            edtEmail.setText(emailInscrit);
            edtPassword.requestFocus();
        } else {
            edtEmail.setText(emailMemorise);
        }

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String mdp = edtPassword.getText().toString();

            // Validation des saisies
            if (email.isEmpty()) {
                edtEmail.setError("Saisissez votre email");
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                edtEmail.setError("Email invalide");
                return;
            }
            if (mdp.length() < 6) {
                edtPassword.setError("Au moins 6 caractères");
                return;
            }

            User user = databaseHelper.connecter(email, mdp); // SELECT dans la table utilisateur
            if (user == null) {
                Toast.makeText(this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
                return;
            }

            emailMemorise = checkRemember.isChecked() ? email : "";
            DataStore.utilisateurConnecte = user.getId();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("userId", user.getId());
            startActivity(intent);
            finish(); // le bouton Retour ne revient pas à l'écran de connexion
        });

        txtInscription.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        txtForgot.setOnClickListener(v ->
                Toast.makeText(this, "Fonctionnalité bientôt disponible", Toast.LENGTH_SHORT).show());
    }

    // Libérer la connexion à la base quand l'écran est détruit
    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }
}
