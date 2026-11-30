package com.example.minishopmanager

import android.content.Context
import org.json.JSONObject

// Un produit du catalogue : identifiant, nom, prix (en DT), image (ressource drawable), catégorie et description
data class Produit(
    val id: Int,
    val nom: String,
    val prix: Int,
    val image: Int,
    val categorie: String,
    val description: String,
)

// Lecture du catalogue local assets/produits.json (TP3)
object Catalogue {

    fun charger(context: Context): ArrayList<Produit> {
        val produits = ArrayList<Produit>()
        val jsonString = context.assets.open("produits.json").bufferedReader().use { it.readText() }
        val jsonArray = JSONObject(jsonString).getJSONArray("produits")
        for (i in 0 until jsonArray.length()) {
            val p = jsonArray.getJSONObject(i)
            // Retrouver l'image (drawable) à partir de son nom écrit dans le JSON
            val image = context.resources.getIdentifier(p.getString("image"), "drawable", context.packageName)
            produits.add(
                Produit(
                    p.getInt("id"), p.getString("nom"), p.getInt("prix"), image,
                    p.getString("categorie"), p.getString("description"),
                )
            )
        }
        return produits
    }

    fun produit(context: Context, id: Int): Produit? = charger(context).firstOrNull { it.id == id }

    // Liste des catégories (dans l'ordre du fichier) avec le nombre de produits de chacune
    fun categories(context: Context): List<Pair<String, List<Produit>>> =
        charger(context).groupBy { it.categorie }.toList()
}

// Prix au format « 1 299 DT »
fun prixTexte(prix: Int): String = String.format(java.util.Locale.FRANCE, "%,d DT", prix).replace(' ', ' ').replace(' ', ' ')
