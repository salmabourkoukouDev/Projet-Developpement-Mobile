# ShopEasy — Application mobile de vente en ligne

Projet universitaire de développement mobile réalisé avec Android Studio en **Java et XML**.
EMSI — 4ᵉ année Ingénierie Informatique & Réseaux — 2026/2027 — **Groupe 12**

Membres : Widad Ait Issa, Salma Bourkoukou, Selma Belattar, Khadija Ezzaytouni

## Lancer le projet

1. Android Studio → *Open* → choisir le dossier `ProjetMobile`.
2. Attendre la synchronisation Gradle, puis *Run* sur un émulateur ou un téléphone.
3. Compte de test : **demo@shopeasy.ma / 123456** (ou créer un compte).

## Fonctionnalités (fiche de conception)

| | Fonctionnalité | Activité | Layout |
|---|---|---|---|
| F1 | Inscription | `RegisterActivity` | `activity_register.xml` |
| F2 | Authentification (écran de lancement) | `LoginActivity` | `activity_login.xml` |
| F3 | Catalogue : liste, recherche, filtre par catégorie | `MainActivity` | `activity_main.xml`, `item_product.xml` |
| F4 | Détails d'un produit + ajout au panier | `ProductDetailActivity` | `activity_product_detail.xml` |
| F5 | Panier : quantités, suppression, total | `CartActivity` | `activity_cart.xml`, `item_cart.xml` |
| F6 | Validation de commande (livraison + paiement) | `CheckoutActivity` | `activity_checkout.xml` |
| F7 | Historique des commandes | `OrdersActivity` | `activity_orders.xml` |

## Navigation et données transmises (Intent explicites)

| Source | Action | Destination | Extras |
|---|---|---|---|
| Login | « Créer un compte » | Register | — |
| Register | « S'inscrire » | Login | `email` |
| Login | « Se connecter » | Main | `userId` |
| Main | clic sur un produit | ProductDetail | `productId` |
| ProductDetail | « Panier » | Cart | (panier partagé via `DataStore`) |
| Main | « Panier (n) » | Cart | — |
| Cart | « Commander » | Checkout | `produits` (ArrayList), `total` |
| Checkout | « Confirmer la commande » | Orders | `orderId`, `montant` |
| Main | « Mes commandes » | Orders | — |
| Main | « Se déconnecter » | Login | — |

## Notions du cours utilisées

- **Layouts** : `LinearLayout` (vertical/horizontal, `layout_weight`, `Space`), `FrameLayout` (image + badge de remise), `TableLayout` (récapitulatif de la commande), `ScrollView`.
- **Widgets** : TextView, EditText (+ `setError` pour la validation), Button, ImageView, CheckBox, Spinner, Toast.
- **Listes** : `ListView` + `ArrayAdapter` avec layout personnalisé et `getView()` (catalogue, panier), `simple_list_item_2` (historique), `notifyDataSetChanged()`.
- **Intent** : `putExtra` / `getStringExtra` / `getIntExtra` / `getDoubleExtra` / `putStringArrayListExtra`.
- **Cycle de vie** : `onRestart()` pour actualiser le bouton « Panier (n) » au retour sur le catalogue.
- **Ressources** : `colors.xml`, `themes.xml`, `styles.xml` (`Champ`, `BoutonBleu`, `BoutonJaune`, `Entete`, `Carte`), `drawable/`.
- **Dialogue** : `AlertDialog` de confirmation avant la déconnexion.

## Design

Style supermarché simple : bleu foncé + jaune « soleil », bandeau bleu en haut de chaque écran, cartes blanches, badges de remise jaunes.

## Structure du code

```
app/src/main/java/com/example/projetmobile/
├── LoginActivity.java, RegisterActivity.java, MainActivity.java,
│   ProductDetailActivity.java, CartActivity.java, CheckoutActivity.java, OrdersActivity.java
├── model/   User, Product, CartItem, Order
└── data/    DataStore  (données en mémoire : utilisateurs, produits, panier, commandes)
```

## Stockage des données

Conformément aux consignes du projet, l'application
est développée en Java et XML, sans base de données.

La classe DataStore utilise des ArrayList pour gérer
les utilisateurs, les produits, le panier et les commandes.

Les données sont conservées en mémoire pendant
l'exécution de l'application.

## Finalisation du projet

- [ ] Intégration des contributions des quatre membres
- [ ] Tests des sept activités
- [ ] Vérification de la navigation
- [ ] Correction des erreurs
- [ ] Génération de l'APK final


## Répartition du travail

| Membre | Partie |
|---|---|
| Salma Bourkoukou | Base commune (`DataStore`, modèles, couleurs/thème, Manifest) + F3 Catalogue |
| Widad Ait Issa | F1 Inscription + F2 Authentification |
| Selma Belattar | F4 Détails produit + F5 Panier |
| Khadija Ezzaytouni | F6 Validation de commande + F7 Historique |
