package com.example.minishopmanager

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Afficher le nom reçu depuis l'écran de connexion
        val username = intent.getStringExtra("USERNAME")
        findViewById<TextView>(R.id.tvBienvenue).text = "Bienvenue $username"

        // Ouvrir l'écran du catalogue au clic sur le bouton
        val btnCatalogue = findViewById<Button>(R.id.btnCatalogue)
        btnCatalogue.setOnClickListener {
            val intent = Intent(this, CatalogueActivity::class.java)
            startActivity(intent)
        }
    }
}
