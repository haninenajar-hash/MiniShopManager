package com.example.minishopmanager

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView

// ArrayAdapter personnalisé : affiche l'image, le nom, la catégorie et le prix de chaque produit
class ProduitAdapter(context: Context, produits: List<Produit>) :
    ArrayAdapter<Produit>(context, 0, produits) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // Réutiliser la vue si elle existe déjà, sinon la créer à partir de item_produit.xml
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_produit, parent, false)

        val produit = getItem(position)!!
        view.findViewById<ImageView>(R.id.ivProduit).setImageResource(produit.image)
        view.findViewById<TextView>(R.id.tvNomProduit).text = produit.nom
        view.findViewById<TextView>(R.id.tvCategorieProduit).text = produit.categorie
        view.findViewById<TextView>(R.id.tvPrixProduit).text = prixTexte(produit.prix)

        return view
    }
}
