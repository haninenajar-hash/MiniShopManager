package com.example.minishopmanager

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        prefs = getSharedPreferences("MiniShopPrefs", MODE_PRIVATE)

        // Reconnexion : préremplir le champ utilisateur s'il a été mémorisé
        etUsername.setText(prefs.getString("USERNAME", ""))
        cbRemember.isChecked = prefs.getBoolean("REMEMBER", false)

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            if (username.isEmpty()) {
                Toast.makeText(this, "Veuillez saisir votre nom d'utilisateur", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // "Se souvenir de moi" : sauvegarder ou effacer les préférences
            val editor = prefs.edit()
            if (cbRemember.isChecked) {
                editor.putString("USERNAME", username)
                editor.putBoolean("REMEMBER", true)
            } else {
                editor.clear()
            }
            editor.apply()

            // Ouvrir l'écran d'accueil en transmettant le nom de l'utilisateur
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("USERNAME", username)
            startActivity(intent)
            finish()
        }
    }
}
