package com.lyam.jeux.puzzles

/** Données de l'énigme 5 : quatre interrupteurs à actionner dans l'ordre déduit des affiches. */
object LaunchCode {
    val names = arrayOf("PRESSION", "GUIDAGE", "MOTEURS", "ALLUMAGE")

    /** Ordre d'actionnement (indices dans names) : guidage, pression, moteurs, allumage. */
    val order = intArrayOf(1, 0, 2, 3)
}
