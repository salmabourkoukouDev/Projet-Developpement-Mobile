package com.example.projetmobile.data;

import com.example.projetmobile.R;
import com.example.projetmobile.model.CartItem;
import com.example.projetmobile.model.Order;
import com.example.projetmobile.model.Product;
import com.example.projetmobile.model.User;

import java.util.ArrayList;
// Réalisé par : Salma Bourkoukou — Groupe 12
/**
 * Stockage des données EN MÉMOIRE (ArrayList static).
 *
 * Les données sont partagées par toutes les activités tant que l'application tourne,
 * mais elles sont perdues à la fermeture de l'application.
 *
 * Étape suivante du projet (chapitre persistance) : remplacer le contenu de ces
 * méthodes par des requêtes SQLite / Room / API REST, SANS changer les activités.
 */
public class DataStore {

    public static final String[] CATEGORIES = {
            "Toutes", "Électronique", "Vêtements", "Maison", "Beauté"
    };

    private static final ArrayList<User> users = new ArrayList<>();
    private static final ArrayList<Product> products = new ArrayList<>();
    private static final ArrayList<CartItem> cart = new ArrayList<>();
    private static final ArrayList<Order> orders = new ArrayList<>();

    private static int nextUserId = 1;
    private static int nextOrderId = 1001;

    // Bloc exécuté une seule fois, au premier accès à la classe
    static {
        // Compte de démonstration
        users.add(new User(nextUserId++, "Demo", "ShopEasy", "demo@shopeasy.ma", "0600000000", "123456"));

        //                      id, nom, catégorie, prix, ancien prix, note, avis, description, image
        products.add(new Product(1, "Casque Bluetooth ANC", "Électronique", 349.0, 499.0, 4.5, 128,
                "Casque sans fil avec réduction active du bruit, autonomie de 30 heures, micro intégré et pliable.",
                R.drawable.prod_headphones));
        products.add(new Product(2, "Smartphone X12 128 Go", "Électronique", 2499.0, 2899.0, 4.3, 342,
                "Écran 6,5 pouces 90 Hz, 128 Go de stockage, double caméra 50 MP, batterie 5000 mAh.",
                R.drawable.prod_phone));
        products.add(new Product(3, "Montre connectée Fit", "Électronique", 799.0, 0, 4.1, 76,
                "Suivi du sommeil, du rythme cardiaque et des pas. Étanche, autonomie de 7 jours.",
                R.drawable.prod_watch));
        products.add(new Product(4, "T-shirt 100 % coton", "Vêtements", 99.0, 129.0, 4.6, 54,
                "T-shirt 100 % coton, coupe classique, disponible du S au XL.",
                R.drawable.prod_tshirt));
        products.add(new Product(5, "Sneakers Urban", "Vêtements", 459.0, 599.0, 4.4, 210,
                "Baskets légères et confortables pour un usage quotidien, semelle amortissante.",
                R.drawable.prod_shoe));
        products.add(new Product(6, "Sac à dos 25 L", "Vêtements", 299.0, 0, 4.7, 93,
                "Sac à dos 25 L avec compartiment pour ordinateur portable 15 pouces, tissu imperméable.",
                R.drawable.prod_bag));
        products.add(new Product(7, "Lampe de bureau LED", "Maison", 189.0, 249.0, 4.2, 38,
                "Lampe LED à intensité réglable, 3 températures de couleur et port USB de recharge.",
                R.drawable.prod_lamp));
        products.add(new Product(8, "Set de 4 tasses", "Maison", 149.0, 0, 4.0, 22,
                "Lot de 4 tasses en céramique de 350 ml, passe au lave-vaisselle et au micro-ondes.",
                R.drawable.prod_mug));
        products.add(new Product(9, "Parfum Ambre 100 ml", "Beauté", 399.0, 549.0, 4.8, 167,
                "Eau de parfum 100 ml aux notes boisées et ambrées, longue tenue.",
                R.drawable.prod_perfume));
        products.add(new Product(10, "Crème hydratante", "Beauté", 119.0, 0, 4.5, 61,
                "Crème visage hydratante pour tous types de peau, 50 ml, sans parfum.",
                R.drawable.prod_cream));
    }

    // ===================== Utilisateurs =====================

    public static boolean emailExiste(String email) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) return true;
        }
        return false;
    }

    public static User ajouterUtilisateur(String nom, String prenom, String email,
                                          String telephone, String motDePasse) {
        User u = new User(nextUserId++, nom, prenom, email, telephone, motDePasse);
        users.add(u);
        return u;
    }

    /** Retourne l'utilisateur si email + mot de passe sont corrects, sinon null. */
    public static User connecter(String email, String motDePasse) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getMotDePasse().equals(motDePasse)) {
                return u;
            }
        }
        return null;
    }

    public static User getUtilisateur(int id) {
        for (User u : users) {
            if (u.getId() == id) return u;
        }
        return null;
    }

    // ===================== Produits =====================

    public static ArrayList<Product> getProduits() {
        return products;
    }

    public static Product getProduit(int id) {
        for (Product p : products) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    /** Filtre par texte recherché et par catégorie ("Toutes" = pas de filtre). */
    public static ArrayList<Product> rechercher(String texte, String categorie) {
        ArrayList<Product> resultat = new ArrayList<>();
        String t = texte.trim().toLowerCase();
        for (Product p : products) {
            boolean okTexte = t.isEmpty() || p.getNom().toLowerCase().contains(t);
            boolean okCategorie = categorie.equals("Toutes") || p.getCategorie().equals(categorie);
            if (okTexte && okCategorie) resultat.add(p);
        }
        return resultat;
    }

    // ===================== Panier =====================

    public static ArrayList<CartItem> getPanier() {
        return cart;
    }

    public static void ajouterAuPanier(Product p, int quantite) {
        for (CartItem item : cart) {
            if (item.getProduit().getId() == p.getId()) {
                item.setQuantite(item.getQuantite() + quantite);
                return;
            }
        }
        cart.add(new CartItem(p, quantite));
    }

    public static int nombreArticles() {
        int n = 0;
        for (CartItem item : cart) n += item.getQuantite();
        return n;
    }

    public static double totalPanier() {
        double total = 0;
        for (CartItem item : cart) total += item.getSousTotal();
        return total;
    }

    public static void viderPanier() {
        cart.clear();
    }

    // ===================== Commandes =====================

    public static Order ajouterCommande(int userId, String date, ArrayList<String> produits,
                                        double montant, String adresse, String paiement) {
        Order o = new Order(nextOrderId++, userId, date, produits, montant, adresse, paiement, "En préparation");
        orders.add(0, o); // la plus récente en premier
        return o;
    }

    public static ArrayList<Order> getCommandes(int userId) {
        ArrayList<Order> resultat = new ArrayList<>();
        for (Order o : orders) {
            if (o.getUserId() == userId) resultat.add(o);
        }
        return resultat;
    }

    // ===================== Session =====================

    /** Identifiant de l'utilisateur connecté (-1 = personne). */
    public static int utilisateurConnecte = -1;

    public static void deconnecter() {
        utilisateurConnecte = -1;
        viderPanier();
    }

    /** Formate un prix : 349.0 -> "349,00 DH" */
    public static String prix(double valeur) {
        return String.format(java.util.Locale.FRANCE, "%.2f DH", valeur);
    }

    /** Livraison gratuite à partir de ce montant */
    public static final double LIVRAISON_GRATUITE_DES = 500.0;
    public static final double FRAIS_LIVRAISON = 30.0;

    public static double fraisLivraison(double sousTotal) {
        return sousTotal >= LIVRAISON_GRATUITE_DES ? 0 : FRAIS_LIVRAISON;
    }
}
