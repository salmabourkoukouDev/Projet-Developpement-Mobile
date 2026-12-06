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

/**
 * F1 : Inscription.
 *  - "S'inscrire" -> LoginActivity (email de l'utilisateur)
 * Réalisé par : Widad Ait Issa — Groupe 12, ShopEasy
 */
public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText edtNom = findViewById(R.id.edtNom);
        EditText edtPrenom = findViewById(R.id.edtPrenom);
        EditText edtEmail = findViewById(R.id.edtEmail);
        EditText edtTelephone = findViewById(R.id.edtTelephone);
        EditText edtPassword = findViewById(R.id.edtPassword);
        EditText edtConfirm = findViewById(R.id.edtConfirm);
        CheckBox checkConditions = findViewById(R.id.checkConditions);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView txtLogin = findViewById(R.id.txtLogin);

        btnRegister.setOnClickListener(v -> {
            String nom = edtNom.getText().toString().trim();
            String prenom = edtPrenom.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String telephone = edtTelephone.getText().toString().trim();
            String mdp = edtPassword.getText().toString();
            String confirm = edtConfirm.getText().toString();

            // ===== Validation des saisies =====
            if (nom.isEmpty()) {
                edtNom.setError("Champ obligatoire");
                return;
            }
            if (prenom.isEmpty()) {
                edtPrenom.setError("Champ obligatoire");
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                edtEmail.setError("Email invalide");
                return;
            }
            if (DataStore.emailExiste(email)) {
                edtEmail.setError("Cet email est déjà utilisé");
                return;
            }
            if (telephone.length() != 10 || !telephone.startsWith("0")) {
                edtTelephone.setError("10 chiffres, commence par 0");
                return;
            }
            if (mdp.length() < 6) {
                edtPassword.setError("Au moins 6 caractères");
                return;
            }
            if (!mdp.equals(confirm)) {
                edtConfirm.setError("Les mots de passe ne correspondent pas");
                return;
            }
            if (!checkConditions.isChecked()) {
                Toast.makeText(this, "Veuillez accepter les conditions d'utilisation",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            DataStore.ajouterUtilisateur(nom, prenom, email, telephone, mdp);
            Toast.makeText(this, "Compte créé ! Connectez-vous.", Toast.LENGTH_SHORT).show();

            // Retour à l'écran de connexion avec l'email pré-rempli
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
            finishAffinity(); // ferme l'ancien écran de connexion et celui-ci
        });

        // LoginActivity est toujours dans la pile : finish() suffit pour y revenir
        txtLogin.setOnClickListener(v -> finish());
    }
}
