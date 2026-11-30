# eCom

Boutique e-commerce locale : application Android et version web, utilisables de bout en bout sans Firebase.

## Comptes de démo

| Rôle   | Téléphone  | Mot de passe |
|--------|------------|--------------|
| Client | 0612345678 | user123      |
| Admin  | 0000       | admin        |

Codes promo (éditables côté admin) : `WELCOME10` (−10 %), `ATLAS50` (−50 DH), `LIVRAISON` (port offert). Livraison offerte dès 500 DH. TVA 20 %. Paiement à la livraison.

## Version web (PWA)

```bash
cd web && python3 -m http.server 8765 --bind 127.0.0.1
```

Puis ouvrir `http://127.0.0.1:8765`. Catalogue avec photos, tailles / couleurs, avis, favoris, carnet d’adresses, annulation, ticket imprimable, admin (stock bas, codes promo, CA, export CSV). L’app est installable (manifest + service worker). Les données restent dans `localStorage`.

## Application Android

Android Studio / JDK 17+, *Open* sur ce dossier, puis *Run*.

```bash
./gradlew :app:assembleDebug
```

L’APK est dans `app/build/outputs/apk/debug/`.

Parcours : français, Material 3, fiches produit (variantes, similaires, avis), favoris, adresses, filtres catalogue, confirmation, ticket, admin (stock bas, promos, CA, CSV).

## Tests métier

```bash
./scripts/run-shop-tests.sh
```
