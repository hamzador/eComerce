# eCom

Application Android e-commerce locale, désormais utilisable de bout en bout sans Firebase.

## État précédent

Le dépôt d’origine (2019) était un tutoriel inachevé :

- connexion / inscription / catalogue / fiche produit / écran admin partiels
- ajout au panier incomplet (écriture Firebase sans confirmation)
- panier sans total ni paiement
- commandes, profil, recherche, catégories et mot de passe oublié non branchés
- dépendance à un projet Firebase de 2019 et à JCenter (indisponible)

## Ce qui fonctionne maintenant

Tout le parcours boutique est local (données persistées sur l’appareil) :

1. Inscription, connexion client / admin, se souvenir de moi, mot de passe oublié, déconnexion
2. Catalogue prérempli (12 produits), recherche, filtre par catégorie
3. Fiche produit, quantité, ajout au panier
4. Panier avec total, modification de quantité, suppression, checkout
5. Commande avec adresse, historique et statut (non expédiée / expédiée)
6. Profil (nom, adresse, photo)
7. Admin : ajout de produit par catégorie, liste / suppression, commandes, expédition

Comptes de démo :

| Rôle   | Téléphone  | Mot de passe |
|--------|------------|--------------|
| Client | 0612345678 | user123      |
| Admin  | 0000       | admin        |

## Lancer l’app

Android Studio Hedgehog+ / JDK 17+, puis *Open* sur ce dossier et *Run*.

```bash
./gradlew :app:assembleDebug
```

L’APK se trouve dans `app/build/outputs/apk/debug/`.

## Tests métier

Les règles boutique (compte, panier, commande, recherche, admin) sont couvertes sans émulateur :

```bash
./scripts/run-shop-tests.sh
```
