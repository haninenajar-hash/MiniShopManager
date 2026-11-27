package com.example.minishopmanager

import android.os.Bundle
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CatalogueActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalogue)

        val listView = findViewById<ListView>(R.id.listViewProduits)

        // Charger les noms des produits définis dans strings.xml
        val noms = resources.getStringArray(R.array.produits)

        // Une image pour chaque produit (même ordre que le tableau "produits")
        val images = intArrayOf(
            R.drawable.ic_telephone,
            R.drawable.ic_casque,
            R.drawable.ic_montre,
            R.drawable.ic_chargeur,
            R.drawable.ic_accessoires,
            R.drawable.ic_cosmetiques
        )

        // Construire la liste des produits
        val produits = ArrayList<Produit>()
        for (i in noms.indices) {
            produits.add(Produit(noms[i], images[i]))
        }

        // L'adaptateur lie la liste des produits au ListView
        val adapter = ProduitAdapter(this, produits)
        listView.adapter = adapter

        // Gérer le clic sur un produit
        listView.setOnItemClickListener { _, _, position, _ ->
            val produit = produits[position]
            Toast.makeText(this, "Produit sélectionné : ${produit.nom}", Toast.LENGTH_SHORT).show()
        }
    }
}
