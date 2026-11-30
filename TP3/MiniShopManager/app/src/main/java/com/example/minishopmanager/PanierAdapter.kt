package com.example.minishopmanager

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView

/**
 * ArrayAdapter des lignes du panier : image, nom, prix unitaire, quantité modifiable, sous-total.
 * Les boutons appellent l'activité (changement de quantité, suppression) qui met la base à jour.
 */
class PanierAdapter(
    context: Context,
    lignes: List<LignePanier>,
    private val images: Map<Int, Int>,
    private val changerQuantite: (LignePanier, Int) -> Unit,
    private val supprimer: (LignePanier) -> Unit,
) : ArrayAdapter<LignePanier>(context, 0, lignes) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_panier, parent, false)
        val ligne = getItem(position)!!

        images[ligne.produitId]?.let { view.findViewById<ImageView>(R.id.ivProduit).setImageResource(it) }
        view.findViewById<TextView>(R.id.tvNom).text = ligne.nom
        view.findViewById<TextView>(R.id.tvPrixUnitaire).text = "${prixTexte(ligne.prix)} l'unité"
        view.findViewById<TextView>(R.id.tvQuantite).text = ligne.quantite.toString()
        view.findViewById<TextView>(R.id.tvSousTotal).text = prixTexte(ligne.sousTotal)

        view.findViewById<View>(R.id.btnMoins).setOnClickListener { changerQuantite(ligne, ligne.quantite - 1) }
        view.findViewById<View>(R.id.btnPlus).setOnClickListener { changerQuantite(ligne, ligne.quantite + 1) }
        view.findViewById<View>(R.id.btnSupprimer).apply {
            contentDescription = "Retirer ${ligne.nom} du panier"
            setOnClickListener { supprimer(ligne) }
        }
        return view
    }
}
