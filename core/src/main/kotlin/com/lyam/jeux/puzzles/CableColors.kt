package com.lyam.jeux.puzzles

import com.badlogic.gdx.graphics.Color

/** Couleurs des câbles, partagées entre l'énigme et le décor (voyants du mur). */
object CableColors {
    val names = arrayOf("ROUGE", "BLEU", "JAUNE", "VERT")
    val colors = arrayOf(
        Color(0.90f, 0.20f, 0.20f, 1f),
        Color(0.20f, 0.40f, 1.00f, 1f),
        Color(1.00f, 0.85f, 0.10f, 1f),
        Color(0.20f, 0.80f, 0.30f, 1f)
    )

    /** Câble attendu sur chaque prise, de gauche à droite (indices dans colors). */
    val solution = intArrayOf(2, 0, 3, 1)
}
