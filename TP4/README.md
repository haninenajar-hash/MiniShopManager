# TP4 – Flutter : premiers pas (Hello World & compteur)

Travaux pratiques de **Programmation Mobile** – L3 GTIC, ISET'COM (2026–2027).
Enseignantes : Asma Ayari & Ameni Chouikhi – Outil : Android Studio / VS Code.

## Objectifs du TP

1. Découvrir et manipuler les **composants de base** de Flutter.
2. Comprendre l'**organisation d'un projet Flutter** (widgets, pages, navigation).

## Contenu du dossier

```
TP4/
├── hello_world/   # Premier projet : « Hello World ! » (code du sujet)
├── compteur/      # Exercice : application compteur (figures de la page 6 du sujet)
└── screenshots/   # Captures d'écran sur émulateur Android
```

### Structure d'un projet Flutter

| Élément | Rôle |
|---|---|
| `lib/main.dart` | Fichier principal contenant le code Dart de l'application |
| `pubspec.yaml` | Configuration : nom, version, dépendances, assets |
| `android/` | Code natif spécifique à Android (projets créés avec `--platforms android`) |
| `test/widget_test.dart` | Test de widget exécuté avec `flutter test` |

### 1. hello_world

- `MyApp` : widget racine **sans état** (`StatelessWidget`) qui retourne un `MaterialApp`
  (`debugShowCheckedModeBanner: false`, titre « Hello World Flutter »).
- `HomePage` : un `Scaffold` avec un `AppBar` « Mon Premier Projet Flutter » et, au centre,
  le texte **« Hello World ! »** (taille 24, gras).

### 2. compteur (exercice)

À partir du squelette du sujet (`MyApp` + `HomePage` affichant « Bonjour Flutter ! »), l'écran devient
un compteur identique aux figures de la page 6 :

- `HomePage` devient un **`StatefulWidget`** : son état `_compteur` est modifié par `setState()`,
  ce qui redessine l'écran.
- `AppBar` « Flutter Demo Home Page » (couleur `inversePrimary` du thème violet),
  texte « You have pushed the button this many times: » et valeur du compteur au centre (`Column`).
- `FloatingActionButton` avec l'icône **+** : chaque appui incrémente le compteur (0 → 1 → 2 → 3…).

## Notions utilisées

`runApp`, `StatelessWidget` / `StatefulWidget` + `State`, `setState`, `MaterialApp`, `ThemeData` /
`ColorScheme.fromSeed`, `Scaffold`, `AppBar`, `Center`, `Column`, `Text` / `TextStyle`,
`FloatingActionButton`, `Icon`, tests de widgets (`flutter_test`).

## Installation et exécution

Prérequis : Flutter SDK (testé avec Flutter 3.50.1 / Dart 3.14), Android SDK, un émulateur Android
(vérifier avec `flutter doctor`).

```bash
git clone https://github.com/haninenajar-hash/MiniShopManager.git
cd MiniShopManager/TP4/compteur      # ou TP4/hello_world
flutter pub get
flutter run                          # lance l'application sur l'émulateur
flutter test                         # exécute le test de widget
```

Dans Android Studio : **File → Open** sur le dossier `TP4/hello_world` ou `TP4/compteur`,
sélectionner l'émulateur puis **Run ▶**. Dans VS Code : ouvrir le dossier puis **F5**.

> Remarque : le code utilise `import 'package:flutter/material.dart';` comme dans le cours.
> Depuis Flutter 3.47, `flutter analyze` signale cet import comme *déprécié* (simple « info ») au profit de
> `package:material_ui/material_ui.dart`, mais il compile et fonctionne normalement.

> Configuration Android : les projets utilisent **Gradle 9.6.0** et **AGP 9.4.1** (au lieu de Gradle 9.5.0 /
> AGP 9.3.1 proposés par le modèle `flutter create`), versions déjà utilisées par les TP Android précédents.
> La compilation Android de Flutter 3.50 nécessite le **NDK 28.2.13676358** (installable depuis
> Android Studio : *SDK Manager → SDK Tools → NDK (Side by side)*).

## Tests effectués

- `flutter test` : **All tests passed** pour les deux projets
  (hello_world : titre + texte affichés ; compteur : 0 → 3 après 3 appuis sur « + »).
- `flutter analyze` : aucune erreur ni avertissement (uniquement l'info de dépréciation ci-dessus).
- Exécution réelle de l'interface (build web local) : hello_world affiche « Mon Premier Projet Flutter » et
  « Hello World ! » ; le compteur affiche 0 puis **3** après trois clics sur « + », comme les figures du sujet.
- Exécution sur l'émulateur Android Pixel 7 (API 37) après `flutter build apk --debug` :
  hello_world affiche le titre et « Hello World ! » ; compteur : 0 au démarrage puis **3** après trois appuis sur « + ».

## Captures d'écran (émulateur Android)

| Hello World | Compteur (0) | Compteur (3 appuis) |
|---|---|---|
| ![](screenshots/01_hello_world.png) | ![](screenshots/02_compteur_0.png) | ![](screenshots/03_compteur_3.png) |
