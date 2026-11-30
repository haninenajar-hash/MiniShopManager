package com.example.minishopmanager

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

/** Historique des commandes de l'utilisateur connecté ; un clic affiche le détail. */
class CommandesActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_commandes)
        configurerToolbar(getString(R.string.mes_commandes))

        configurerVide(findViewById(R.id.vide), R.drawable.ic_commandes,
            getString(R.string.aucune_commande), getString(R.string.aucune_commande_message), getString(R.string.voir_catalogue)) {
            startActivity(Intent(this, CatalogueActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (isFinishing) return
        val commandes = db.commandes(utilisateur)
        val listView = findViewById<ListView>(R.id.listViewCommandes)
        listView.adapter = CommandeAdapter(this, commandes)
        listView.setOnItemClickListener { _, _, position, _ -> afficherDetail(commandes[position]) }
        findViewById<View>(R.id.vide).visibility = if (commandes.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun afficherDetail(commande: Commande) {
        val detail = buildString {
            db.lignesCommande(commande.id).forEach { appendLine(it) }
            val frais = DBHelper.fraisLivraison(commande.livraison)
            appendLine("Livraison — ${if (frais == 0) "gratuit" else prixTexte(frais)}")
            appendLine()
            appendLine("Total : ${prixTexte(commande.total)}")
            appendLine()
            appendLine("${commande.client} · +216 ${commande.telephone}")
            appendLine(commande.livraison)
            append(commande.adresse)
        }
        AlertDialog.Builder(this)
            .setTitle("Commande n° ${commande.id} — ${commande.date}")
            .setMessage(detail)
            .setPositiveButton("Fermer", null)
            .show()
    }
}

/** ArrayAdapter de l'historique : numéro, date, nombre d'articles, mode de réception, total. */
class CommandeAdapter(context: Context, commandes: List<Commande>) : ArrayAdapter<Commande>(context, 0, commandes) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_commande, parent, false)
        val commande = getItem(position)!!
        view.findViewById<TextView>(R.id.tvNumero).text = "Commande n° ${commande.id}"
        view.findViewById<TextView>(R.id.tvInfos).text =
            "${commande.date} · ${commande.nbArticles} article(s)\n${commande.livraison}"
        view.findViewById<TextView>(R.id.tvTotal).text = prixTexte(commande.total)
        return view
    }
}
