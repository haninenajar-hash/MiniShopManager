package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import androidx.core.view.isVisible
import com.google.android.material.textfield.TextInputLayout

/** Finalisation : coordonnées du client, mode de réception, récapitulatif puis enregistrement SQLite. */
class CommandeActivity : BaseActivity() {

    override val afficherPanier = false

    private lateinit var etNom: EditText
    private lateinit var etTelephone: EditText
    private lateinit var etAdresse: EditText
    private lateinit var rgLivraison: RadioGroup

    private val livraison get() =
        if (rgLivraison.checkedRadioButtonId == R.id.rbDomicile) DBHelper.LIVRAISON_DOMICILE else DBHelper.RETRAIT_MAGASIN

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_commande)
        configurerToolbar(getString(R.string.commande))

        etNom = findViewById(R.id.etNom)
        etTelephone = findViewById(R.id.etTelephone)
        etAdresse = findViewById(R.id.etAdresse)
        rgLivraison = findViewById(R.id.rgLivraison)

        // Coordonnées de la dernière commande préremplies (SharedPreferences)
        if (savedInstanceState == null) {
            etNom.setText(prefs.getString("CLIENT_NOM_$utilisateur", ""))
            etTelephone.setText(prefs.getString("CLIENT_TEL_$utilisateur", ""))
            etAdresse.setText(prefs.getString("CLIENT_ADRESSE_$utilisateur", ""))
        }

        effacerErreursEnSaisie(R.id.tilNom, R.id.tilTelephone, R.id.tilAdresse)
        rgLivraison.setOnCheckedChangeListener { _, _ -> afficherRecapitulatif() }
        findViewById<Button>(R.id.btnValider).setOnClickListener { valider() }
        afficherRecapitulatif()
    }

    // Lignes du panier + frais de livraison + total ; l'adresse n'est demandée que pour la livraison
    private fun afficherRecapitulatif() {
        val lignes = db.panier(utilisateur)
        if (lignes.isEmpty()) {
            finish()
            return
        }
        val recap = findViewById<LinearLayout>(R.id.recap)
        recap.removeAllViews()
        fun ligne(libelle: String, montant: String, gras: Boolean = false) {
            val vue = LayoutInflater.from(this).inflate(R.layout.ligne_recap, recap, false)
            vue.findViewById<TextView>(R.id.tvLibelle).apply {
                text = libelle
                if (gras) setTypeface(typeface, android.graphics.Typeface.BOLD)
            }
            vue.findViewById<TextView>(R.id.tvMontant).apply {
                text = montant
                if (gras) setTypeface(typeface, android.graphics.Typeface.BOLD)
            }
            recap.addView(vue)
        }
        lignes.forEach { ligne("${it.quantite} × ${it.nom}", prixTexte(it.sousTotal)) }
        val frais = DBHelper.fraisLivraison(livraison)
        ligne("Livraison", if (frais == 0) "Gratuit" else prixTexte(frais))
        val total = lignes.sumOf { it.sousTotal } + frais
        ligne("Total à payer", prixTexte(total), gras = true)

        findViewById<TextInputLayout>(R.id.tilAdresse).isVisible = livraison == DBHelper.LIVRAISON_DOMICILE
        findViewById<Button>(R.id.btnValider).text = "Confirmer la commande · ${prixTexte(total)}"
    }

    private fun valider() {
        val nom = etNom.text.toString().trim()
        val telephone = etTelephone.text.toString().trim()
        val adresse = etAdresse.text.toString().trim()
        val domicile = livraison == DBHelper.LIVRAISON_DOMICILE

        val tilNom = findViewById<TextInputLayout>(R.id.tilNom)
        val tilTelephone = findViewById<TextInputLayout>(R.id.tilTelephone)
        val tilAdresse = findViewById<TextInputLayout>(R.id.tilAdresse)
        tilNom.error = if (nom.length < 3) "Indiquez votre nom et prénom" else null
        tilTelephone.error = if (!telephone.matches(Regex("\\d{8}"))) "Numéro à 8 chiffres" else null
        tilAdresse.error = if (domicile && adresse.length < 8) "Indiquez une adresse complète" else null
        if (tilNom.error != null || tilTelephone.error != null || tilAdresse.error != null) return

        val numero = db.passerCommande(utilisateur, nom, telephone, if (domicile) adresse else "Magasin MiniShop", livraison)
        prefs.edit()
            .putString("CLIENT_NOM_$utilisateur", nom)
            .putString("CLIENT_TEL_$utilisateur", telephone)
            .putString("CLIENT_ADRESSE_$utilisateur", if (domicile) adresse else prefs.getString("CLIENT_ADRESSE_$utilisateur", ""))
            .apply()

        val commande = db.commandes(utilisateur).first { it.id.toLong() == numero }
        startActivity(Intent(this, ConfirmationActivity::class.java)
            .putExtra(ConfirmationActivity.EXTRA_NUMERO, commande.id)
            .putExtra(ConfirmationActivity.EXTRA_TOTAL, commande.total)
            .putExtra(ConfirmationActivity.EXTRA_LIVRAISON, commande.livraison)
            .putExtra(ConfirmationActivity.EXTRA_ARTICLES, commande.nbArticles))
        finish()
    }
}
