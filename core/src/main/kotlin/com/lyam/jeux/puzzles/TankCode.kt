package com.lyam.jeux.puzzles

import com.badlogic.gdx.graphics.Color

/** Données de l'énigme 3 : trois vannes, chacune reliée à un cadran de pression dans le sas. */
object TankCode {
    val names = arrayOf("ORANGE", "CYAN", "ROSE")
    val colors = arrayOf(
        Color(1f, 0.55f, 0.1f, 1f),
        Color(0.2f, 0.9f, 1f, 1f),
        Color(1f, 0.4f, 0.75f, 1f)
    )

    /** Pression lue sur le cadran de chaque vanne. */
    val pressures = intArrayOf(7, 2, 5)

    /** Ordre d'ouverture : de la pression la plus faible à la plus forte. */
    val order: IntArray = pressures.indices.sortedBy { pressures[it] }.toIntArray()
}
