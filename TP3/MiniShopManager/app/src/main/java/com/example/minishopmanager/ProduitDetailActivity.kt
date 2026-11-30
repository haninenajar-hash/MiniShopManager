package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar

/** Fiche d'un produit : informations, choix de la quantité et ajout au panier SQLite. */
class ProduitDetailActivity : BaseActivity() {

    private var quantite = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_produit_detail)

        val produit = Catalogue.produit(this, intent.getIntExtra(EXTRA_PRODUIT_ID, -1))
        if (produit == null) {
            Toast.makeText(this, "Produit introuvable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        configurerToolbar(produit.nom)

        // Quantité conservée en cas de rotation de l'écran (cycle de vie)
        quantite = savedInstanceState?.getInt("QUANTITE") ?: 1

        findViewById<ImageView>(R.id.ivProduit).setImageResource(produit.image)
        findViewById<TextView>(R.id.tvCategorie).text = produit.categorie
        findViewById<TextView>(R.id.tvNom).text = produit.nom
        findViewById<TextView>(R.id.tvPrix).text = prixTexte(produit.prix)
        findViewById<TextView>(R.id.tvDescription).text = produit.description

        val selecteur = findViewById<View>(R.id.selecteur)
        val tvQuantite = selecteur.findViewById<TextView>(R.id.tvQuantite)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)
        fun afficherQuantite() {
            tvQuantite.text = quantite.toString()
            tvTotal.text = prixTexte(produit.prix * quantite)
        }
        afficherQuantite()
        selecteur.findViewById<View>(R.id.btnMoins).setOnClickListener {
            if (quantite > 1) quantite--
            afficherQuantite()
        }
        selecteur.findViewById<View>(R.id.btnPlus).setOnClickListener {
            if (quantite < QUANTITE_MAX) quantite++
            afficherQuantite()
        }

        findViewById<Button>(R.id.btnAjouter).setOnClickListener {
            db.ajouterAuPanier(utilisateur, produit, quantite)
            majBadgePanier()
            Snackbar.make(it, "$quantite × ${produit.nom} ajouté au panier", Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.barreAchat)
                .setAction("Voir le panier") { startActivity(Intent(this, PanierActivity::class.java)) }
                .show()
            quantite = 1
            afficherQuantite()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("QUANTITE", quantite)
    }

    companion object {
        const val EXTRA_PRODUIT_ID = "PRODUIT_ID"
        const val QUANTITE_MAX = 10
    }
}
