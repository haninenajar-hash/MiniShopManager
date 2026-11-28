# TP5 – Flutter : navigation, ListView et MiniShop Manager

Travaux pratiques de **Programmation Mobile** – L3 GTIC, ISET'COM (2026–2027).
Enseignantes : Asma Ayari & Ameni Chouikhi – Outil : Android Studio / VS Code.

## Objectifs du TP

1. Utiliser `Navigator.push()` et `Navigator.pop()` pour passer d'un écran à un autre.
2. Afficher une liste dynamique avec `ListView`.
3. Reproduire le **MiniShop Manager** déjà réalisé en Android, mais avec Flutter.

## Contenu du dossier

```
TP5/
├── navigation_app/     # Exercice : 2 écrans (main.dart + page2.dart)
├── minishop_manager/   # Travail à faire : catalogue + produits ajoutés
└── screenshots/        # Captures d'écran sur émulateur Android
```

### 1. navigation_app (exercice)

| Fichier | Contenu |
|---|---|
| `lib/main.dart` | `MyApp` + **Écran 1 : Accueil** (`HomePage`) : texte « Bienvenue dans Flutter » et bouton « Aller à la page suivante » → `Navigator.push(context, MaterialPageRoute(...))` |
| `lib/page2.dart` | **Écran 2 : Message** (`SecondPage`) : texte « Vous êtes sur le deuxième écran » et bouton « Retour » → `Navigator.pop(context)` |

Chaque écran possède son propre `Scaffold` (avec `AppBar`).

### 2. minishop_manager (travail à faire)

Arborescence imposée par le sujet :

```
lib/
├── main.dart                 # MiniShopApp (MaterialApp, thème teal) → CataloguePage
├── product.dart              # classe Product (name: String, price: double, constructeur basique)
├── catalogue_page.dart       # Écran 1 : catalogue fixe dans un ListView.builder
├── added_products_page.dart  # Écran 2 : produits ajoutés (StatefulWidget)
└── added_list.dart           # List<Product> addedProducts = [];  (liste globale en mémoire)
```

- **Catalogue** (catalogue fixe imposé : Téléphone 1200, Casque Bluetooth 150, Montre connectée 300,
  Chargeur USB 40, Clavier Sans Fil 80) affiché avec `ListView.builder` ; chaque `ListTile` montre
  le nom, le prix et une icône de panier.
- **Clic sur un produit** : `addedProducts.add(p)` puis `SnackBar` « **Produit ajouté : NomProduit** ».
- **AppBar** : icône panier (`IconButton`) qui ouvre la page des produits ajoutés avec `Navigator.push`.
- **Produits ajoutés** : liste dynamique des produits, ou le texte « **Aucun produit ajouté pour le moment** ».
- **Bouton « Vider la liste »** en bas : `addedProducts.clear()` dans `setState()` (rafraîchit l'affichage)
  puis `SnackBar` « **Liste vidée** ».
- Aucune base de données : les données sont stockées dans la liste globale `addedProducts`.

> Le texte des SnackBars suit l'énoncé (« Produit ajouté : NomProduit ») et l'icône de l'AppBar suit le
> rendu attendu du sujet (icône panier `Icons.shopping_cart`).

## Notions utilisées

`Navigator.push` / `Navigator.pop`, `MaterialPageRoute`, `Scaffold`, `AppBar` + `actions`, `IconButton`,
`ListView.builder`, `ListTile`, `StatelessWidget` / `StatefulWidget` + `setState`, `ScaffoldMessenger` +
`SnackBar`, `Column` / `Expanded`, opérateur ternaire, classe Dart avec constructeur, variable globale.

## Installation et exécution

Prérequis : Flutter SDK (testé avec Flutter 3.50.1 / Dart 3.14), Android SDK avec le
**NDK 28.2.13676358**, un émulateur Android (vérifier avec `flutter doctor`).

```bash
git clone https://github.com/haninenajar-hash/MiniShopManager.git
cd MiniShopManager/TP5/minishop_manager      # ou TP5/navigation_app
flutter pub get
flutter run                                  # lance l'application sur l'émulateur
flutter test                                 # exécute les tests de widgets
```

Dans Android Studio : **File → Open** sur `TP5/navigation_app` ou `TP5/minishop_manager`, choisir
l'émulateur puis **Run ▶**. Dans VS Code : ouvrir le dossier puis **F5**.

> Comme au TP4 : imports `package:flutter/material.dart` (ceux du cours, signalés « dépréciés » par
> `flutter analyze` depuis Flutter 3.47 mais fonctionnels) et configuration Android Gradle 9.6.0 / AGP 9.4.1.

## Tests effectués

- `flutter test` : **All tests passed**
  - navigation_app : écran 1 → clic → écran 2 → « Retour » → écran 1 ;
  - minishop_manager : 5 produits affichés ; ajout de 2 produits + SnackBar ; page « Produits ajoutés » ;
    « Vider la liste » → liste vide, message et SnackBar « Liste vidée » ; retour au catalogue.
- `flutter analyze` : aucune erreur ni avertissement (uniquement l'info de dépréciation de l'import).
- **Émulateur Android Pixel 7 (API 37)** (`flutter build apk --debug` + installation) : mêmes scénarios
  vérifiés à la main, aucun crash.

## Captures d'écran (émulateur Android)

| Navigation – Écran 1 | Navigation – Écran 2 |
|---|---|
| ![](screenshots/01_navigation_accueil.png) | ![](screenshots/02_navigation_page2.png) |

| MiniShop – Catalogue + SnackBar | MiniShop – Produits ajoutés | MiniShop – Liste vidée |
|---|---|---|
| ![](screenshots/03_minishop_catalogue_snackbar.png) | ![](screenshots/04_minishop_produits_ajoutes.png) | ![](screenshots/05_minishop_liste_videe.png) |
