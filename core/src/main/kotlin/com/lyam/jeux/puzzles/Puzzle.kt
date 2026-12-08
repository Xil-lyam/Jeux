package com.lyam.jeux.puzzles

/** Contrat commun à toutes les énigmes du jeu. */
interface Puzzle {
    /** Vrai quand l'énigme est résolue. */
    val solved: Boolean

    /** Vrai quand le panneau de l'énigme est affiché. */
    val isOpen: Boolean

    fun open()
    fun close()
}
