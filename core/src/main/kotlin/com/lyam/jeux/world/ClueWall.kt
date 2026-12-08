package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.lyam.jeux.puzzles.AirlockCode
import com.lyam.jeux.puzzles.CableColors

/** Mur du fond : schéma électrique, écrans à chiffres et affiches (indices des énigmes 1 et 2). */
class ClueWall(private val b: WorldBuilder) {
    /** Chiffres des écrans : affichés seulement quand la base a du courant. */
    val digitInstances = mutableListOf<ModelInstance>()
    private val segments = mutableListOf<SevenSegment>()
    private val paper = Color(0.85f, 0.80f, 0.65f, 1f)
    private val ink = Color(0.15f, 0.20f, 0.45f, 1f)

    init {
        addSchema()
        addScreen(-5.5f, CableColors.colors[3], AirlockCode.digits[0], "VERT")
        addScreen(5.5f, CableColors.colors[0], AirlockCode.digits[1], "ROUGE")
        addScreen(2.6f, CableColors.colors[1], AirlockCode.digits[3], "BLEU")
        addCrewPoster()
        addProcedurePoster()
    }

    private fun addSchema() {
        b.addObject(0f, 2.6f, -7.74f, 7.4f, 1.2f, 0.1f, Color(0.07f, 0.09f, 0.13f, 1f),
            "Schema electrique",
            "Quatre voyants colores. Les prises du coffret se lisent de gauche a droite.",
            false)
        for (i in 0 until 4) {
            val color = CableColors.colors[CableColors.solution[i]]
            b.addBox(-2.4f + 1.6f * i, 2.6f, -7.66f, 0.6f, 0.6f, 0.1f, color, false)
        }
    }

    private fun addScreen(x: Float, color: Color, digit: Int, name: String) {
        b.addObject(x, 1.5f, -7.74f, 1.1f, 0.9f, 0.1f, Color(0.05f, 0.06f, 0.09f, 1f),
            "Ecran " + name, "Ecran de controle " + name + ". Il s'allume quand la base a du courant.",
            false)
        val segment = SevenSegment(color, b.attributes)
        segments.add(segment)
        digitInstances.addAll(segment.build(digit, x, 1.5f, -7.66f))
    }

    private fun addCrewPoster() {
        b.addObject(-5.7f, 2.7f, -7.74f, 1.8f, 1.2f, 0.1f, paper,
            "Affiche : Equipage",
            "L'equipage de la mission : un casque bleu par astronaute.", false)
        val count = AirlockCode.digits[2]
        for (i in 0 until count) {
            val x = -5.7f + (i - (count - 1) / 2f) * 0.3f
            b.addBox(x, 2.7f, -7.66f, 0.2f, 0.3f, 0.06f, ink, false)
        }
    }

    private fun addProcedurePoster() {
        b.addObject(5.7f, 2.7f, -7.74f, 1.8f, 1.2f, 0.1f, paper,
            "Affiche : Procedure du sas",
            "PROCEDURE SAS : ecran VERT, ecran ROUGE, effectif de l'equipage, ecran BLEU.",
            false)
        val order = arrayOf(CableColors.colors[3], CableColors.colors[0], ink, CableColors.colors[1])
        for (i in 0 until 4) {
            b.addBox(5.7f - 0.6f + 0.4f * i, 2.7f, -7.66f, 0.25f, 0.25f, 0.06f, order[i], false)
        }
    }

    fun dispose() {
        for (segment in segments) segment.dispose()
    }
}
