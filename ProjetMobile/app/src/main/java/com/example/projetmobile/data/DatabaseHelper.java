package com.example.projetmobile.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.projetmobile.model.CartItem;
import com.example.projetmobile.model.Product;
import com.example.projetmobile.model.User;

import java.util.ArrayList;

/**
 * Base de données SQLite de l'application (approche directe : SQLiteOpenHelper).
 *
 * Fichier : shopeasy.db — 3 tables :
 *  - utilisateur : comptes créés à l'inscription
 *  - panier      : articles du panier de chaque utilisateur (CRUD complet)
 *  - commande    : commandes validées
 *
 * Les produits restent dans DataStore (catalogue fixe avec leurs images).
 *
 * Réalisé par : Salma Bourkoukou — Groupe 12
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "shopeasy.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // Appelée une seule fois, quand la base n'existe pas encore
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE utilisateur (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT NOT NULL, " +
                "prenom TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "telephone TEXT, " +
                "mot_de_passe TEXT NOT NULL)");

        db.execSQL("CREATE TABLE panier (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "produit_id INTEGER NOT NULL, " +
                "quantite INTEGER NOT NULL, " +
                "FOREIGN KEY (user_id) REFERENCES utilisateur(id))");

        db.execSQL("CREATE TABLE commande (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "date TEXT NOT NULL, " +
                "produits TEXT NOT NULL, " +
                "montant REAL NOT NULL, " +
                "adresse TEXT NOT NULL, " +
                "paiement TEXT NOT NULL, " +
                "statut TEXT NOT NULL, " +
                "FOREIGN KEY (user_id) REFERENCES utilisateur(id))");

        // Compte de démonstration
        ContentValues v = new ContentValues();
        v.put("nom", "Demo");
        v.put("prenom", "ShopEasy");
        v.put("email", "demo@shopeasy.ma");
        v.put("telephone", "0600000000");
        v.put("mot_de_passe", "123456");
        db.insert("utilisateur", null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 : aucune migration nécessaire.
    }

    // ===================== Utilisateurs =====================

    /** INSERT — retourne l'id du nouvel utilisateur, ou -1 en cas d'échec. */
    public long ajouterUtilisateur(String nom, String prenom, String email,
                                   String telephone, String motDePasse) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nom", nom);
        values.put("prenom", prenom);
        values.put("email", email.toLowerCase());
        values.put("telephone", telephone);
        values.put("mot_de_passe", motDePasse);
        return db.insert("utilisateur", null, values);
    }

    public boolean emailExiste(String email) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM utilisateur WHERE email = ?",
                new String[]{email.toLowerCase()});
        boolean existe = c.getCount() > 0;
        c.close();
        return existe;
    }

    /** SELECT — retourne l'utilisateur si email + mot de passe sont corrects, sinon null. */
    public User connecter(String email, String motDePasse) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM utilisateur WHERE email = ? AND mot_de_passe = ?",
                new String[]{email.toLowerCase(), motDePasse});
        User user = null;
        if (c.moveToFirst()) {
            user = lireUtilisateur(c);
        }
        c.close();
        return user;
    }

    public User getUtilisateur(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM utilisateur WHERE id = ?",
                new String[]{String.valueOf(id)});
        User user = null;
        if (c.moveToFirst()) {
            user = lireUtilisateur(c);
        }
        c.close();
        return user;
    }

    private User lireUtilisateur(Cursor c) {
        return new User(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("nom")),
                c.getString(c.getColumnIndexOrThrow("prenom")),
                c.getString(c.getColumnIndexOrThrow("email")),
                c.getString(c.getColumnIndexOrThrow("telephone")),
                c.getString(c.getColumnIndexOrThrow("mot_de_passe")));
    }

    // ===================== Panier (CRUD) =====================

    /** INSERT ou UPDATE : si le produit est déjà dans le panier, on augmente la quantité. */
    public void ajouterAuPanier(int userId, int produitId, int quantite) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, quantite FROM panier WHERE user_id = ? AND produit_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(produitId)});

        if (c.moveToFirst()) {
            long id = c.getLong(c.getColumnIndexOrThrow("id"));
            int ancienne = c.getInt(c.getColumnIndexOrThrow("quantite"));
            modifierQuantite(id, ancienne + quantite);
        } else {
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("produit_id", produitId);
            values.put("quantite", quantite);
            db.insert("panier", null, values);
        }
        c.close();
    }

    /** SELECT — articles du panier sous forme de liste (pour l'ArrayAdapter de CartActivity). */
    public ArrayList<CartItem> getPanier(int userId) {
        ArrayList<CartItem> liste = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, produit_id, quantite FROM panier WHERE user_id = ? ORDER BY id",
                new String[]{String.valueOf(userId)});

        while (c.moveToNext()) {
            long id = c.getLong(c.getColumnIndexOrThrow("id"));
            int produitId = c.getInt(c.getColumnIndexOrThrow("produit_id"));
            int quantite = c.getInt(c.getColumnIndexOrThrow("quantite"));
            Product p = DataStore.getProduit(produitId);
            if (p != null) {
                liste.add(new CartItem(id, p, quantite));
            }
        }
        c.close();
        return liste;
    }

    /** UPDATE — retourne le nombre de lignes modifiées. */
    public int modifierQuantite(long idPanier, int quantite) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("quantite", quantite);
        return db.update("panier", values, "id = ?",
                new String[]{String.valueOf(idPanier)});
    }

    /** DELETE — retourne le nombre de lignes supprimées. */
    public int supprimerDuPanier(long idPanier) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("panier", "id = ?",
                new String[]{String.valueOf(idPanier)});
    }

    /** DELETE — vide le panier de l'utilisateur après une commande. */
    public int viderPanier(int userId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("panier", "user_id = ?",
                new String[]{String.valueOf(userId)});
    }

    public int nombreArticles(int userId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT SUM(quantite) FROM panier WHERE user_id = ?",
                new String[]{String.valueOf(userId)});
        int n = 0;
        if (c.moveToFirst()) {
            n = c.getInt(0); // SUM vaut NULL si le panier est vide -> getInt retourne 0
        }
        c.close();
        return n;
    }

    // ===================== Commandes =====================

    /** INSERT — retourne le numéro de la commande, ou -1 en cas d'échec. */
    public long ajouterCommande(int userId, String date, String produits, double montant,
                                String adresse, String paiement) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("date", date);
        values.put("produits", produits);
        values.put("montant", montant);
        values.put("adresse", adresse);
        values.put("paiement", paiement);
        values.put("statut", "En préparation");
        return db.insert("commande", null, values);
    }

    /**
     * SELECT pour le SimpleCursorAdapter de OrdersActivity.
     *  - id AS _id : colonne obligatoire pour SimpleCursorAdapter
     *  - titre / details : textes affichés dans simple_list_item_2
     */
    public Cursor afficherCommandes(int userId) {
        return getReadableDatabase().rawQuery(
                "SELECT id AS _id, " +
                        "'Commande n°' || id AS titre, " +
                        "date || '  •  ' || replace(printf('%.2f', montant), '.', ',') || ' DH  •  ' || statut AS details, " +
                        "produits, montant, adresse, paiement, statut " +
                        "FROM commande WHERE user_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(userId)});
    }
}
