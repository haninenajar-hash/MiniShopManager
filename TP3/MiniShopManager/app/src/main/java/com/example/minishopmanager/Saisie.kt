package com.example.minishopmanager

import android.app.Activity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputLayout

// Le message d'erreur d'un champ disparaît dès que l'utilisateur corrige sa saisie
fun Activity.effacerErreursEnSaisie(vararg ids: Int) {
    for (id in ids) {
        val champ = findViewById<TextInputLayout>(id)
        champ.editText?.doAfterTextChanged { champ.error = null }
    }
}
