package com.example.minishopmanager

import android.content.ContentValues
import android.os.Bundle
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class CatalogueActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_catalogue)

        val listView = findViewById<ListView>(R.id.listViewProduits)

        // Charger les produits depuis assets/produits.json
        val produits = lireProduitsDepuisJSON()

        // L'adaptateur lie la liste des produits au ListView
        val adapter = ProduitAdapter(this, produits)
        listView.adapter = adapter

        // Clic sur un produit : ajout dans la table "panier" + Toast de confirmation
        listView.setOnItemClickListener { _, _, position, _ ->
            val produit = produits[position]

            val dbHelper = DBHelper(this)
            val db = dbHelper.writableDatabase
            val values = ContentValues().apply {
                put("nom", produit.nom)
                put("prix", produit.prix)
            }
            db.insert("panier", null, values)
            db.close()

            Toast.makeText(this, "${produit.nom} ajouté au panier", Toast.LENGTH_SHORT).show()
        }
    }

    // Lire le fichier JSON et construire la liste des produits
    private fun lireProduitsDepuisJSON(): ArrayList<Produit> {
        val produits = ArrayList<Produit>()
        val inputStream = assets.open("produits.json")
        val jsonString = inputStream.bufferedReader().use { it.readText() }

        val jsonObject = JSONObject(jsonString)
        val jsonArray = jsonObject.getJSONArray("produits")
        for (i in 0 until jsonArray.length()) {
            val p = jsonArray.getJSONObject(i)
            // Retrouver l'image (drawable) à partir de son nom écrit dans le JSON
            val image = resources.getIdentifier(p.getString("image"), "drawable", packageName)
            produits.add(Produit(p.getString("nom"), p.getInt("prix"), image))
        }
        return produits
    }
}
