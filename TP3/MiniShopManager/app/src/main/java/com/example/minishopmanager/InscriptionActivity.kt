package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputLayout

/** Création d'un compte local : contrôles de saisie puis enregistrement dans la table utilisateurs. */
class InscriptionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inscription)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = getString(R.string.inscription)
        toolbar.setNavigationIcon(R.drawable.ic_retour)
        toolbar.setNavigationContentDescription("Retour")
        toolbar.setNavigationOnClickListener { finish() }

        effacerErreursEnSaisie(R.id.tilUsername, R.id.tilPassword, R.id.tilConfirmation)
        findViewById<Button>(R.id.btnCreer).setOnClickListener { creerCompte() }
    }

    private fun creerCompte() {
        val tilUsername = findViewById<TextInputLayout>(R.id.tilUsername)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val tilConfirmation = findViewById<TextInputLayout>(R.id.tilConfirmation)
        val username = findViewById<EditText>(R.id.etUsername).text.toString().trim()
        val password = findViewById<EditText>(R.id.etPassword).text.toString()
        val confirmation = findViewById<EditText>(R.id.etConfirmation).text.toString()

        tilUsername.error = when {
            username.length < 3 -> "3 caractères minimum"
            username.contains(' ') -> "Le nom ne doit pas contenir d'espace"
            else -> null
        }
        tilPassword.error = if (!motDePasseValide(password)) "6 caractères minimum, dont une lettre et un chiffre" else null
        tilConfirmation.error = if (confirmation != password) "Les mots de passe ne correspondent pas" else null
        if (tilUsername.error != null || tilPassword.error != null || tilConfirmation.error != null) return

        val db = DBHelper(this)
        val cree = db.inscrire(username, password)
        db.close()
        if (!cree) {
            tilUsername.error = "Ce nom d'utilisateur est déjà utilisé"
            return
        }

        Toast.makeText(this, "Compte créé, vous pouvez vous connecter", Toast.LENGTH_SHORT).show()
        // Retour à la connexion avec le nom prérempli
        startActivity(Intent(this, LoginActivity::class.java)
            .putExtra("USERNAME", username)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        finish()
    }

    companion object {
        fun motDePasseValide(motDePasse: String) =
            motDePasse.length >= 6 && motDePasse.any { it.isLetter() } && motDePasse.any { it.isDigit() }
    }
}
