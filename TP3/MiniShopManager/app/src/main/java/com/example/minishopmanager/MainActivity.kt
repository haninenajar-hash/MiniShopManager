package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

/** Accueil : bienvenue, résumé du panier et des commandes, liste des catégories du catalogue. */
class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_main)
        configurerToolbar(getString(R.string.accueil), retour = false)

        // Afficher le nom reçu depuis l'écran de connexion
        val username = intent.getStringExtra("USERNAME") ?: utilisateur
        findViewById<TextView>(R.id.tvBienvenue).text = "Bienvenue $username"

        afficherCategories()

        findViewById<LinearLayout>(R.id.blocPanier).setOnClickListener {
            startActivity(Intent(this, PanierActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.blocCommandes).setOnClickListener {
            startActivity(Intent(this, CommandesActivity::class.java))
        }
        // Ouvrir l'écran du catalogue complet au clic sur le bouton
        findViewById<Button>(R.id.btnCatalogue).setOnClickListener {
            startActivity(Intent(this, CatalogueActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (isFinishing) return
        // Le résumé est recalculé à chaque retour sur l'accueil (données SQLite à jour)
        val lignes = db.panier(utilisateur)
        val nombre = lignes.sumOf { it.quantite }
        findViewById<TextView>(R.id.tvResumePanier).text = "$nombre article(s)"
        findViewById<TextView>(R.id.tvTotalPanier).text = if (nombre == 0) "Vide" else prixTexte(lignes.sumOf { it.sousTotal })

        val commandes = db.commandes(utilisateur)
        findViewById<TextView>(R.id.tvResumeCommandes).text = commandes.size.toString()
        findViewById<TextView>(R.id.tvDerniereCommande).text =
            commandes.firstOrNull()?.let { "Dernière : ${it.date.substringBefore(' ')}" } ?: "Aucune"
    }

    // Une ligne par catégorie (lue depuis le JSON) ; un clic ouvre le catalogue filtré
    private fun afficherCategories() {
        val conteneur = findViewById<LinearLayout>(R.id.listeCategories)
        for ((categorie, produits) in Catalogue.categories(this)) {
            val ligne = LayoutInflater.from(this).inflate(R.layout.item_categorie, conteneur, false)
            ligne.findViewById<ImageView>(R.id.ivCategorie).setImageResource(produits.first().image)
            ligne.findViewById<TextView>(R.id.tvNomCategorie).text = categorie
            ligne.findViewById<TextView>(R.id.tvNombreProduits).text = produits.size.toString()
            ligne.contentDescription = "$categorie, ${produits.size} produit(s)"
            ligne.setOnClickListener {
                val intent = Intent(this, CatalogueActivity::class.java)
                intent.putExtra(CatalogueActivity.EXTRA_CATEGORIE, categorie)
                startActivity(intent)
            }
            conteneur.addView(ligne)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        menu.add(0, R.id.action_deconnexion, 1, R.string.deconnexion)
            .setIcon(R.drawable.ic_deconnexion)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_deconnexion) {
            AlertDialog.Builder(this)
                .setTitle(R.string.deconnexion)
                .setMessage("Votre panier reste enregistré pour votre prochaine connexion.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton(R.string.deconnexion) { _, _ -> deconnecter() }
                .show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun deconnecter() {
        prefs.edit().remove(LoginActivity.CLE_SESSION).apply()
        startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        finish()
    }
}
