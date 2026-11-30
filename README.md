# eCom

Boutique e-commerce locale : application Android et version web, utilisables de bout en bout sans Firebase.

## Comptes de démo

| Rôle   | Téléphone  | Mot de passe |
|--------|------------|--------------|
| Client | 0612345678 | user123      |
| Admin  | 0000       | admin        |

Codes promo : `WELCOME10` (−10 %), `ATLAS50` (−50 DH), `LIVRAISON` (port offert). Livraison offerte dès 500 DH. TVA 20 %. Paiement à la livraison.

## Version web

```bash
cd web && python3 -m http.server 8765 --bind 127.0.0.1
```

Puis ouvrir `http://127.0.0.1:8765`. Catalogue, panier, checkout, commandes et admin (édition, filtres, CA du jour) fonctionnent dans le navigateur. Les données restent dans `localStorage`.

## Application Android

Android Studio / JDK 17+, *Open* sur ce dossier, puis *Run*.

```bash
./gradlew :app:assembleDebug
```

L’APK est dans `app/build/outputs/apk/debug/`.

Parcours : français, Material 3, stock, codes promo, TVA, livraison, confirmation de commande, admin (édition produit, filtres, CA du jour).

## Tests métier

```bash
./scripts/run-shop-tests.sh
```
