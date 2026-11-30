package com.example.minishopmanager

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Menu
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

/**
 * Comportements communs aux écrans de l'utilisateur connecté :
 * barre du haut (titre, retour), icône du panier avec son compteur, accès à la base et à la session.
 */
open class BaseActivity : AppCompatActivity() {

    protected lateinit var prefs: SharedPreferences
    protected lateinit var db: DBHelper
    private var badge: TextView? = null
    private var actionPanier: View? = null

    /** Faux sur l'écran du panier lui-même. */
    protected open val afficherPanier = true

    /** Nom de l'utilisateur connecté (session conservée dans SharedPreferences). */
    protected val utilisateur: String get() = prefs.getString(LoginActivity.CLE_SESSION, "") ?: ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences(LoginActivity.PREFS, MODE_PRIVATE)
        db = DBHelper(this)
        // Session absente (déconnexion) : retour à l'écran de connexion
        if (utilisateur.isEmpty()) {
            startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            finish()
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    protected fun configurerToolbar(titre: String, retour: Boolean = true) {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = titre
        if (retour) {
            toolbar.setNavigationIcon(R.drawable.ic_retour)
            toolbar.setNavigationContentDescription("Retour")
            toolbar.setNavigationOnClickListener { finish() }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (!afficherPanier) return super.onCreateOptionsMenu(menu)
        menuInflater.inflate(R.menu.menu_principal, menu)
        actionPanier = menu.findItem(R.id.action_panier).actionView
        badge = actionPanier?.findViewById(R.id.badgePanier)
        actionPanier?.setOnClickListener { startActivity(Intent(this, PanierActivity::class.java)) }
        majBadgePanier()
        return true
    }

    override fun onResume() {
        super.onResume()
        majBadgePanier()
    }

    /** Met à jour le nombre d'articles affiché sur l'icône du panier. */
    protected fun majBadgePanier() {
        if (utilisateur.isEmpty()) return
        val nombre = db.nombreArticles(utilisateur)
        badge?.text = if (nombre > 99) "99" else nombre.toString()
        badge?.visibility = if (nombre > 0) View.VISIBLE else View.GONE
        actionPanier?.contentDescription = "Panier, $nombre article(s)"
    }

    /** Affiche un état vide (icône, titre, message, bouton) dans une vue incluse « vue_vide ». */
    protected fun configurerVide(vue: View, icone: Int, titre: String, message: String, bouton: String, action: () -> Unit) {
        vue.findViewById<android.widget.ImageView>(R.id.ivVide).setImageResource(icone)
        vue.findViewById<TextView>(R.id.tvVideTitre).text = titre
        vue.findViewById<TextView>(R.id.tvVideMessage).text = message
        vue.findViewById<TextView>(R.id.btnVide).apply {
            text = bouton
            setOnClickListener { action() }
        }
    }
}
