package com.example.minishopmanager

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE)

        // Session encore ouverte (application relancée) : accès direct à l'accueil
        val session = prefs.getString(CLE_SESSION, "") ?: ""
        if (session.isNotEmpty()) {
            ouvrirAccueil(session)
            return
        }

        setContentView(R.layout.activity_login)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)

        // Reconnexion : préremplir le champ utilisateur s'il a été mémorisé (TP3)
        etUsername.setText(prefs.getString("USERNAME", ""))
        cbRemember.isChecked = prefs.getBoolean("REMEMBER", false)
        intent.getStringExtra("USERNAME")?.let { etUsername.setText(it) }

        effacerErreursEnSaisie(R.id.tilUsername, R.id.tilPassword)
        findViewById<Button>(R.id.btnLogin).setOnClickListener { connecter() }
        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) connecter()
            false
        }
        findViewById<Button>(R.id.btnInscription).setOnClickListener {
            startActivity(Intent(this, InscriptionActivity::class.java))
        }
    }

    private fun connecter() {
        val tilUsername = findViewById<TextInputLayout>(R.id.tilUsername)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val username = findViewById<EditText>(R.id.etUsername).text.toString().trim()
        val password = findViewById<EditText>(R.id.etPassword).text.toString()

        tilUsername.error = if (username.isEmpty()) "Veuillez saisir votre nom d'utilisateur" else null
        tilPassword.error = if (password.isEmpty()) "Veuillez saisir votre mot de passe" else null
        if (username.isEmpty() || password.isEmpty()) return

        val db = DBHelper(this)
        val valide = db.verifier(username, password)
        db.close()
        if (!valide) {
            tilPassword.error = "Nom d'utilisateur ou mot de passe incorrect"
            return
        }

        // « Se souvenir de moi » : sauvegarder ou effacer le nom mémorisé (TP3)
        val editor = prefs.edit()
        if (findViewById<CheckBox>(R.id.cbRemember).isChecked) {
            editor.putString("USERNAME", username)
            editor.putBoolean("REMEMBER", true)
        } else {
            editor.remove("USERNAME")
            editor.remove("REMEMBER")
        }
        editor.putString(CLE_SESSION, username)
        editor.apply()

        ouvrirAccueil(username)
    }

    // Ouvrir l'écran d'accueil en transmettant le nom de l'utilisateur
    private fun ouvrirAccueil(username: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("USERNAME", username)
        startActivity(intent)
        finish()
    }

    companion object {
        const val PREFS = "MiniShopPrefs"
        const val CLE_SESSION = "SESSION"
    }
}
