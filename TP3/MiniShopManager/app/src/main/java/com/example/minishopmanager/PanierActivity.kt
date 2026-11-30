package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

/** Panier de l'utilisateur (table SQLite panier) : quantités, suppression, total et passage à la commande. */
class PanierActivity : BaseActivity() {

    override val afficherPanier = false

    private val images by lazy { Catalogue.charger(this).associate { it.id to it.image } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_panier)
        configurerToolbar(getString(R.string.panier))

        configurerVide(findViewById(R.id.vide), R.drawable.ic_panier,
            getString(R.string.panier_vide), getString(R.string.panier_vide_message), getString(R.string.voir_catalogue)) {
            startActivity(Intent(this, CatalogueActivity::class.java))
            finish()
        }
        findViewById<Button>(R.id.btnCommander).setOnClickListener {
            startActivity(Intent(this, CommandeActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isFinishing) afficher()
    }

    // Relit le panier dans la base et met l'écran à jour
    private fun afficher() {
        val lignes = db.panier(utilisateur)
        val listView = findViewById<ListView>(R.id.listViewPanier)
        listView.adapter = PanierAdapter(this, lignes, images,
            changerQuantite = { ligne, quantite ->
                db.modifierQuantite(ligne.id, quantite.coerceAtMost(ProduitDetailActivity.QUANTITE_MAX))
                afficher()
            },
            supprimer = { ligne -> confirmerSuppression(ligne) })

        val vide = lignes.isEmpty()
        findViewById<View>(R.id.vide).visibility = if (vide) View.VISIBLE else View.GONE
        listView.visibility = if (vide) View.GONE else View.VISIBLE
        findViewById<View>(R.id.recapitulatif).visibility = if (vide) View.GONE else View.VISIBLE

        val nombre = lignes.sumOf { it.quantite }
        findViewById<TextView>(R.id.tvNbArticles).text = "Total ($nombre article(s))"
        findViewById<TextView>(R.id.tvTotalPanier).text = prixTexte(lignes.sumOf { it.sousTotal })
    }

    private fun confirmerSuppression(ligne: LignePanier) {
        AlertDialog.Builder(this)
            .setMessage("Retirer « ${ligne.nom} » du panier ?")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Retirer") { _, _ ->
                db.supprimerLigne(ligne.id)
                afficher()
            }
            .show()
    }
}
