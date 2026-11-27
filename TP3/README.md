# TP3 – Catalogue dynamique (Android / Kotlin)

Travaux pratiques de **Programmation Mobile** – L3 GTIC, ISET'COM (2026–2027).
Enseignantes : Asma Ayari & Ameni Chouikhi – Outil : Android Studio.

## Objectifs du TP

1. Créer un écran **Login** avec le pattern « **Remember Me** » à l'aide de `SharedPreferences`.
2. Charger un **catalogue local** depuis un fichier **JSON** (`assets/`).
3. Gérer un **panier local** avec **SQLite** pour enregistrer les éléments sélectionnés.

## Contenu du dossier

```
TP3/
├── MesCoursApp/        # Exercice guidé : connexion étudiant, cours (JSON), notes (SQLite)
├── MiniShopManager/    # Travail à faire : login, produits (JSON), panier (SQLite)
└── screenshots/        # Captures d'écran sur émulateur
```

### 1. MesCoursApp (exercice guidé)

| Fichier | Rôle |
|---|---|
| `res/layout/activity_login.xml` | Champ « Nom de l'étudiant », case « Se souvenir de moi », bouton « Connexion » |
| `LoginActivity.kt` | Lit/écrit `CoursPrefs` (`STUDENT`, `REMEMBER`) ; efface les préférences si la case est décochée ; ouvre la liste des cours |
| `assets/cours.json` | 4 cours (nom + coefficient) |
| `res/layout/activity_liste_cours.xml` | `ListView` `listViewCours` |
| `ListeCoursActivity.kt` | Lit le JSON avec `JSONObject`, l'affiche via `ArrayAdapter` ; au clic : Toast + insertion dans `notes` avec une note aléatoire (10–20) |
| `DBHelper.kt` | `SQLiteOpenHelper` : base `cours.db`, table `notes(id, nom, note)` |

### 2. MiniShopManager (travail à faire)

Suite du MiniShop Manager du TP2 (même catalogue avec images et fond coloré) :

1. **Écran Login** (`LoginActivity`, écran de démarrage)
   - « Se souvenir de moi » avec `SharedPreferences` (`MiniShopPrefs` : `USERNAME`, `REMEMBER`).
   - À la reconnexion, le **champ utilisateur est prérempli** ; si la case est décochée, les préférences sont effacées.
   - Contrôle : un Toast demande de saisir le nom si le champ est vide.
2. **Accueil** (`MainActivity`) : « Bienvenue *nom* » (nom transmis par `Intent`) + bouton « Voir le Catalogue ».
3. **Catalogue** (`CatalogueActivity`)
   - Produits lus depuis **`assets/produits.json`** (nom, prix, image) et affichés dans un `ListView` via `ProduitAdapter` (`ArrayAdapter` personnalisé).
4. **Panier SQLite** (`DBHelper`)
   - Base `minishop.db`, table **`panier(id, nom, prix)`**.
   - À chaque clic sur un produit : **une ligne est insérée** dans `panier` et un **Toast** confirme « *Produit* ajouté au panier ».

## Notions utilisées

`SharedPreferences` (`getSharedPreferences`, `edit`, `putString`, `putBoolean`, `clear`, `apply`),
`Intent` + `putExtra`, dossier `assets`, `JSONObject` / `JSONArray`, `ListView` + `ArrayAdapter`,
`SQLiteOpenHelper` (`onCreate`, `onUpgrade`), `ContentValues`, `insert`, `Toast`.

## Installation et exécution

1. Cloner le dépôt :
   ```bash
   git clone https://github.com/haninenajar-hash/MiniShopManager.git
   ```
2. Dans Android Studio : **File → Open** puis choisir `TP3/MesCoursApp` **ou** `TP3/MiniShopManager`.
3. Synchroniser Gradle puis **Run ▶** sur un émulateur (Android 10+, minSdk 29).

Vérifier la base SQLite : **View → Tool Windows → App Inspection → Databases**, puis
`cours.db` → table `notes` (MesCoursApp) ou `minishop.db` → table `panier` (MiniShop Manager).

## Tests effectués (émulateur Pixel 7, API 37)

**MesCoursApp** (scénario du sujet) :
- Saisie « Asma AYARI », case cochée, Connexion → liste des 4 cours chargée depuis `cours.json`.
- Clic sur « Programmation mobile » → Toast « Cours sélectionné : Programmation mobile ».
- Table `notes` après 2 clics : `1|Programmation mobile|12`, `2|Base de données|20`.
- Application relancée → nom prérempli et case cochée.

**MiniShop Manager** :
- Connexion avec un champ vide → Toast « Veuillez saisir votre nom d'utilisateur ».
- Connexion « Hanine » + case cochée → « Bienvenue Hanine » → catalogue (6 produits JSON avec image et prix).
- Clic sur « Casque Bluetooth » puis « Cosmétiques » → Toasts de confirmation ; table `panier` :
  `1|Casque Bluetooth|149`, `2|Cosmétiques|45`.
- Relance → champ « Hanine » prérempli ; après connexion case décochée puis relance → champ vide (préférences effacées).
- `./gradlew assembleDebug testDebugUnitTest` : **BUILD SUCCESSFUL** pour les deux projets ; aucun crash.

## Captures d'écran

| MesCours – Login | MesCours – Cours | MesCours – Relance |
|---|---|---|
| ![](screenshots/01_mescours_login.png) | ![](screenshots/02_mescours_liste_toast.png) | ![](screenshots/03_mescours_relance_remember.png) |

| MiniShop – Login | MiniShop – Accueil | MiniShop – Catalogue / panier | MiniShop – Relance |
|---|---|---|---|
| ![](screenshots/04_minishop_login.png) | ![](screenshots/05_minishop_accueil.png) | ![](screenshots/06_minishop_catalogue_panier.png) | ![](screenshots/07_minishop_relance_remember.png) |
