package com.lyam.jeux.puzzles

/** Indices du bouton INDICE, un par étape : ils orientent le regard sans donner la solution. */
object Hints {
    private val texts = arrayOf(
        "Indice : regarde l'armoire technique, et le schema sur le mur du fond.",
        "Indice : le sas veut 4 chiffres. Lis les ecrans et les affiches du fond.",
        "Indice : dans le sas, compare les cadrans et l'affiche de procedure.",
        "Indice : la carte du ciel est sur le mur sud, la console a l'ouest.",
        "Indice : deux affiches du mur ouest donnent l'ordre des interrupteurs.",
        "Indice : le levier est a cote du pupitre de lancement."
    )

    /** Indice pour l'étape en cours (0 = courant, 5 = levier). */
    fun forStage(stage: Int): String = texts[stage.coerceIn(0, texts.size - 1)]
}
