package com.lyam.jeux.puzzles

import com.badlogic.gdx.graphics.Color

/** Données de l'énigme 4 : trois anneaux de 8 positions, chacun portant 3 étoiles. */
object StarCode {
    const val SLOTS = 8

    /** Rayon de chaque anneau (proportion du plus grand), de l'extérieur vers l'intérieur. */
    val radii = floatArrayOf(1f, 0.68f, 0.37f)
    val colors = arrayOf(
        Color(1f, 0.85f, 0.3f, 1f),
        Color(0.5f, 0.9f, 1f, 1f),
        Color(1f, 0.55f, 0.8f, 1f)
    )

    /** Positions des étoiles sur chaque anneau, avant rotation. */
    val stars = arrayOf(intArrayOf(0, 1, 3), intArrayOf(0, 2, 3), intArrayOf(0, 1, 4))

    /** Rotation de chaque anneau qui reforme la constellation de la carte du ciel. */
    val target = intArrayOf(1, 6, 3)

    /** Rotation de départ (anneaux désalignés). */
    val start = intArrayOf(4, 2, 7)
}
