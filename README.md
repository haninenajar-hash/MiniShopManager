# TP2 – Catalogue statique (Android / Kotlin)

Travaux pratiques de **Programmation Mobile** – L3 GTIC, ISET'COM (2026–2027).
Enseignantes : Asma Ayari & Amani Chouikhi – Outil : Android Studio.

## Objectifs du TP

1. Créer une application simple qui affiche une **liste de pays** à l'aide d'un `ListView`.
2. Gérer le **clic** sur un élément et afficher son nom via un `Toast`.
3. Appliquer le même concept pour afficher les **produits du MiniShop Manager**.

## Contenu du dépôt

Le dossier `TP2/` du dépôt **MiniShopManager** contient deux projets Android Studio indépendants
(le projet du TP1 reste à la racine du dépôt) :

```
TP2/
├── ListePays/          # Exercice : liste de pays (ListView + ArrayAdapter + Toast)
├── MiniShopManager/    # Travail à faire : catalogue de produits du MiniShop Manager
└── screenshots/        # Captures d'écran de l'exécution sur émulateur
```

### 1. ListePays (exercice guidé)

| Fichier | Rôle |
|---|---|
| `res/layout/activity_main.xml` | `ConstraintLayout` contenant le `ListView` `listViewPays` |
| `res/values/strings.xml` | `string-array` **countries** (Allemagne, France, Canada, Afrique du Sud, États-Unis, Italie, Espagne) |
| `MainActivity.kt` | Charge le tableau, crée un `ArrayAdapter` (`simple_list_item_1`) et affiche `Pays sélectionné : …` au clic |

### 2. MiniShopManager (travail à faire)

- **Écran d'accueil** (`MainActivity`) : texte « Bienvenue GTIC L3 » + bouton « Voir le Catalogue » qui ouvre le catalogue avec un `Intent`.
- **Catalogue** (`CatalogueActivity`) : `ListView` qui affiche les produits avec un `ArrayAdapter`.
  - Produits : Téléphone, Casque Bluetooth, Montre connectée, Chargeur USB **+ 2 produits ajoutés : Accessoires et Cosmétiques** (question 7).
  - Au clic sur un produit : `Toast` « **Produit sélectionné : [Nom du produit]** » (ex. « Produit sélectionné : Montre connectée »).
  - **Couleur d'arrière-plan** du catalogue modifiée (`@color/fond_catalogue`) et **une image pour chaque produit** (question 8).

| Fichier | Rôle |
|---|---|
| `res/values/strings.xml` | `string-array` **produits** (noms des 6 produits) |
| `res/values/colors.xml` | Couleur de fond du catalogue et du titre |
| `res/layout/activity_main.xml` | Écran d'accueil |
| `res/layout/activity_catalogue.xml` | Titre + `ListView` `listViewProduits` |
| `res/layout/item_produit.xml` | Présentation d'une ligne : `ImageView` + `TextView` |
| `res/drawable/ic_*.xml` | Images (vector drawables) des 6 produits |
| `Produit.kt` | Classe de données `Produit(nom, image)` |
| `ProduitAdapter.kt` | `ArrayAdapter<Produit>` personnalisé (redéfinit `getView`) pour afficher image + nom |
| `CatalogueActivity.kt` | Construit la liste, branche l'adaptateur et gère le clic (`setOnItemClickListener`) |

## Notions utilisées

`ListView`, `ArrayAdapter` (simple et personnalisé), `string-array` dans `strings.xml`,
`setOnItemClickListener`, `Toast`, `Intent` (navigation entre activités), ressources `drawable` / `color`,
`LayoutInflater`.

## Installation et exécution

Prérequis : Android Studio (AGP 9.4, Gradle 9.6 via le wrapper), Android SDK 37, un émulateur ou un téléphone Android 10+ (minSdk 29).

1. Cloner le dépôt :
   ```bash
   git clone https://github.com/haninenajar-hash/MiniShopManager.git
   ```
2. Dans Android Studio : **File → Open** puis choisir le dossier `TP2/ListePays` **ou** `TP2/MiniShopManager`.
3. Laisser Gradle synchroniser le projet, puis cliquer sur **Run ▶** avec un émulateur démarré.

En ligne de commande (depuis le dossier d'un projet) :
```bash
./gradlew assembleDebug        # compile l'APK
./gradlew installDebug         # installe sur l'émulateur / appareil connecté
```

## Tests effectués

Sur l'émulateur Pixel 7 (Android API 37) :

- ListePays : affichage des 7 pays ; clic sur « France » → Toast « Pays sélectionné : France ».
- MiniShop Manager : accueil → bouton « Voir le Catalogue » → catalogue (6 produits avec image et fond coloré) ;
  clic sur « Montre connectée » → Toast « Produit sélectionné : Montre connectée » ; bouton Retour → accueil.
- `./gradlew assembleDebug` et `./gradlew testDebugUnitTest` : **BUILD SUCCESSFUL** pour les deux projets.

## Captures d'écran

| ListePays | MiniShop – Accueil | MiniShop – Catalogue |
|---|---|---|
| ![ListePays](screenshots/01_listepays_toast.png) | ![Accueil](screenshots/02_minishop_accueil.png) | ![Catalogue](screenshots/03_minishop_catalogue_toast.png) |
