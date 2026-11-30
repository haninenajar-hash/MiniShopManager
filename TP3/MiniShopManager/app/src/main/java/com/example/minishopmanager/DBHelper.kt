package com.example.minishopmanager

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Une ligne du panier de l'utilisateur connecté
data class LignePanier(val id: Int, val produitId: Int, val nom: String, val prix: Int, val quantite: Int) {
    val sousTotal get() = prix * quantite
}

// Une commande passée (avec ses lignes pour l'affichage du détail)
data class Commande(
    val id: Int, val date: String, val client: String, val telephone: String, val adresse: String,
    val livraison: String, val total: Int, val nbArticles: Int,
)

/**
 * Base SQLite locale "minishop.db" :
 * - utilisateurs : comptes (mot de passe haché SHA-256 + sel, jamais en clair)
 * - panier : produits choisis par chaque utilisateur, avec leur quantité
 * - commandes / lignes_commande : commandes validées et leur contenu
 */
class DBHelper(context: Context) : SQLiteOpenHelper(context, "minishop.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE utilisateurs(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom_utilisateur TEXT UNIQUE NOT NULL,
                mot_de_passe TEXT NOT NULL,
                sel TEXT NOT NULL
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE panier(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                utilisateur TEXT NOT NULL,
                produit_id INTEGER NOT NULL,
                nom TEXT,
                prix INTEGER,
                quantite INTEGER NOT NULL DEFAULT 1
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE commandes(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                utilisateur TEXT NOT NULL,
                date TEXT NOT NULL,
                client TEXT NOT NULL,
                telephone TEXT NOT NULL,
                adresse TEXT NOT NULL,
                livraison TEXT NOT NULL,
                total INTEGER NOT NULL
            )
            """
        )
        db.execSQL(
            """
            CREATE TABLE lignes_commande(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                commande_id INTEGER NOT NULL REFERENCES commandes(id),
                nom TEXT,
                prix INTEGER,
                quantite INTEGER
            )
            """
        )
    }

    // Version 1 (TP3) : seule la table panier existait ; on recrée le schéma complet
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS lignes_commande")
        db.execSQL("DROP TABLE IF EXISTS commandes")
        db.execSQL("DROP TABLE IF EXISTS panier")
        db.execSQL("DROP TABLE IF EXISTS utilisateurs")
        onCreate(db)
    }

    // ------------------------------------------------------------ Utilisateurs

    private fun hacher(motDePasse: String, sel: String): String =
        MessageDigest.getInstance("SHA-256").digest((sel + motDePasse).toByteArray())
            .joinToString("") { "%02x".format(it) }

    /** Crée un compte ; renvoie false si le nom d'utilisateur existe déjà. */
    fun inscrire(nomUtilisateur: String, motDePasse: String): Boolean {
        val sel = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
        val values = ContentValues().apply {
            put("nom_utilisateur", nomUtilisateur)
            put("mot_de_passe", hacher(motDePasse, sel))
            put("sel", sel)
        }
        return writableDatabase.insert("utilisateurs", null, values) != -1L
    }

    fun verifier(nomUtilisateur: String, motDePasse: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT mot_de_passe, sel FROM utilisateurs WHERE nom_utilisateur = ?", arrayOf(nomUtilisateur)
        ).use { c ->
            if (!c.moveToFirst()) return false
            return c.getString(0) == hacher(motDePasse, c.getString(1))
        }
    }

    // ------------------------------------------------------------ Panier

    /** Ajoute un produit ; si la ligne existe déjà, sa quantité augmente. */
    fun ajouterAuPanier(utilisateur: String, produit: Produit, quantite: Int) {
        val db = writableDatabase
        db.rawQuery(
            "SELECT id, quantite FROM panier WHERE utilisateur = ? AND produit_id = ?",
            arrayOf(utilisateur, produit.id.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                modifierQuantite(c.getInt(0), c.getInt(1) + quantite)
                return
            }
        }
        val values = ContentValues().apply {
            put("utilisateur", utilisateur)
            put("produit_id", produit.id)
            put("nom", produit.nom)
            put("prix", produit.prix)
            put("quantite", quantite)
        }
        db.insert("panier", null, values)
    }

    fun panier(utilisateur: String): ArrayList<LignePanier> {
        val lignes = ArrayList<LignePanier>()
        readableDatabase.rawQuery(
            "SELECT id, produit_id, nom, prix, quantite FROM panier WHERE utilisateur = ? ORDER BY id", arrayOf(utilisateur)
        ).use { c ->
            while (c.moveToNext()) lignes.add(LignePanier(c.getInt(0), c.getInt(1), c.getString(2), c.getInt(3), c.getInt(4)))
        }
        return lignes
    }

    fun nombreArticles(utilisateur: String): Int =
        readableDatabase.rawQuery("SELECT COALESCE(SUM(quantite), 0) FROM panier WHERE utilisateur = ?", arrayOf(utilisateur))
            .use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }

    fun modifierQuantite(ligneId: Int, quantite: Int) {
        if (quantite <= 0) {
            supprimerLigne(ligneId)
            return
        }
        val values = ContentValues().apply { put("quantite", quantite) }
        writableDatabase.update("panier", values, "id = ?", arrayOf(ligneId.toString()))
    }

    fun supprimerLigne(ligneId: Int) {
        writableDatabase.delete("panier", "id = ?", arrayOf(ligneId.toString()))
    }

    // ------------------------------------------------------------ Commandes

    /** Enregistre la commande et ses lignes puis vide le panier (en une transaction) ; renvoie le numéro. */
    fun passerCommande(utilisateur: String, client: String, telephone: String, adresse: String, livraison: String): Long {
        val lignes = panier(utilisateur)
        val total = lignes.sumOf { it.sousTotal } + fraisLivraison(livraison)
        val db = writableDatabase
        db.beginTransaction()
        try {
            val commande = ContentValues().apply {
                put("utilisateur", utilisateur)
                put("date", SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date()))
                put("client", client)
                put("telephone", telephone)
                put("adresse", adresse)
                put("livraison", livraison)
                put("total", total)
            }
            val id = db.insert("commandes", null, commande)
            for (l in lignes) {
                db.insert("lignes_commande", null, ContentValues().apply {
                    put("commande_id", id)
                    put("nom", l.nom)
                    put("prix", l.prix)
                    put("quantite", l.quantite)
                })
            }
            db.delete("panier", "utilisateur = ?", arrayOf(utilisateur))
            db.setTransactionSuccessful()
            return id
        } finally {
            db.endTransaction()
        }
    }

    fun commandes(utilisateur: String): ArrayList<Commande> {
        val liste = ArrayList<Commande>()
        readableDatabase.rawQuery(
            """
            SELECT c.id, c.date, c.client, c.telephone, c.adresse, c.livraison, c.total,
                   (SELECT COALESCE(SUM(quantite), 0) FROM lignes_commande WHERE commande_id = c.id)
            FROM commandes c WHERE c.utilisateur = ? ORDER BY c.id DESC
            """, arrayOf(utilisateur)
        ).use { c ->
            while (c.moveToNext()) liste.add(
                Commande(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4),
                    c.getString(5), c.getInt(6), c.getInt(7))
            )
        }
        return liste
    }

    /** Lignes d'une commande sous forme de texte : « 2 × Casque Bluetooth — 298 DT ». */
    fun lignesCommande(commandeId: Int): List<String> {
        val lignes = ArrayList<String>()
        readableDatabase.rawQuery(
            "SELECT nom, prix, quantite FROM lignes_commande WHERE commande_id = ? ORDER BY id", arrayOf(commandeId.toString())
        ).use { c ->
            while (c.moveToNext()) lignes.add("${c.getInt(2)} × ${c.getString(0)} — ${prixTexte(c.getInt(1) * c.getInt(2))}")
        }
        return lignes
    }

    companion object {
        const val LIVRAISON_DOMICILE = "Livraison à domicile"
        const val RETRAIT_MAGASIN = "Retrait en magasin"

        fun fraisLivraison(livraison: String) = if (livraison == LIVRAISON_DOMICILE) 7 else 0
    }
}
