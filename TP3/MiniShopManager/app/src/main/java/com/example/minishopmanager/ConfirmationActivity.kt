package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

/** Confirmation affichée après l'enregistrement d'une commande (données reçues par Intent). */
class ConfirmationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmation)

        val numero = intent.getIntExtra(EXTRA_NUMERO, 0)
        val total = intent.getIntExtra(EXTRA_TOTAL, 0)
        val articles = intent.getIntExtra(EXTRA_ARTICLES, 0)
        val livraison = intent.getStringExtra(EXTRA_LIVRAISON) ?: ""

        findViewById<TextView>(R.id.tvNumero).text = "Commande n° $numero"
        findViewById<TextView>(R.id.tvDetailConfirmation).text =
            "$articles article(s) · ${prixTexte(total)}\n$livraison · paiement à la réception"

        findViewById<Button>(R.id.btnMesCommandes).setOnClickListener {
            retourAccueil()
            startActivity(Intent(this, CommandesActivity::class.java))
        }
        findViewById<Button>(R.id.btnAccueil).setOnClickListener { retourAccueil() }
        // Le bouton Retour ramène à l'accueil (le panier vidé n'a plus lieu d'être affiché)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = retourAccueil()
        })
    }

    private fun retourAccueil() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        finish()
    }

    companion object {
        const val EXTRA_NUMERO = "NUMERO"
        const val EXTRA_TOTAL = "TOTAL"
        const val EXTRA_LIVRAISON = "LIVRAISON"
        const val EXTRA_ARTICLES = "ARTICLES"
    }
}
