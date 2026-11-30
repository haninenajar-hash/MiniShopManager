package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import android.widget.TextView

/** Catalogue (TP3) : produits lus depuis assets/produits.json, éventuellement filtrés par catégorie. */
class CatalogueActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_catalogue)

        // Catégorie reçue par Intent (null = tout le catalogue)
        val categorie = intent.getStringExtra(EXTRA_CATEGORIE)
        configurerToolbar(categorie ?: getString(R.string.titre_catalogue))

        val produits = Catalogue.charger(this).filter { categorie == null || it.categorie == categorie }
        findViewById<TextView>(R.id.tvResultat).text = "${produits.size} produit(s)"

        // L'adaptateur lie la liste des produits au ListView
        val listView = findViewById<ListView>(R.id.listViewProduits)
        listView.adapter = ProduitAdapter(this, produits)

        // Clic sur un produit : ouverture de sa fiche (identifiant transmis par Intent)
        listView.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, ProduitDetailActivity::class.java)
            intent.putExtra(ProduitDetailActivity.EXTRA_PRODUIT_ID, produits[position].id)
            startActivity(intent)
        }
    }

    companion object {
        const val EXTRA_CATEGORIE = "CATEGORIE"
    }
}
