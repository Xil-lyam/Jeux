package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.lyam.jeux.puzzles.TankCode

/** Dans la chambre du sas : trois cadrans, une affiche de procédure et le panneau des vannes. */
class TankRoom(private val b: WorldBuilder, skins: Skins) {
    val panel: InteractiveObject
    val digitInstances = mutableListOf<ModelInstance>()
    private val segments = mutableListOf<SevenSegment>()
    private val mine = mutableListOf<InteractiveObject>()
    private val gauge: ModelInstance

    init {
        val dark = Color(0.05f, 0.06f, 0.09f, 1f)
        for (i in 0 until 3) {
            val x = 8.9f + 0.8f * i
            val name = TankCode.names[i]
            mine.add(b.addObject(x, 2f, 2.04f, 0.6f, 0.9f, 0.08f, dark,
                "Cadran " + name, "Cadran de pression " + name + ". Lis le chiffre affiche.", false))
            b.addBox(x, 2.52f, 2.04f, 0.6f, 0.06f, 0.1f, TankCode.colors[i], false)
            val segment = SevenSegment(TankCode.colors[i], b.attributes)
            segments.add(segment)
            digitInstances.addAll(segment.build(TankCode.pressures[i], x, 1.95f, 2.1f))
        }
        mine.add(b.addObject(9.5f, 2.6f, 3.96f, 1.4f, 0.9f, 0.08f, Color(0.85f, 0.80f, 0.65f, 1f),
            "Affiche : Procedure reservoir",
            "PROCEDURE RESERVOIR : ouvrir les vannes de la pression la plus faible a la plus forte.",
            false))
        panel = b.addObject(10.88f, 1.3f, 3f, 0.2f, 1.2f, 1.6f, Color(0.9f, 0.95f, 1f, 1f),
            "Vannes du reservoir", "Trois vannes commandent le reservoir.", false, skins.tech)
        mine.add(panel)
        for (i in 0 until 3) {
            b.addBox(10.72f, 1.3f, 2.4f + 0.6f * i, 0.08f, 0.2f, 0.2f, TankCode.colors[i], false)
        }
        gauge = b.addBox(10.88f, 3f, 3f, 0.1f, 0.5f, 1.2f, Color(0.5f, 0.1f, 0.1f, 1f), false)
        // Rien n'est visable tant que le sas est fermé.
        b.interactives.removeAll(mine)
    }

    /** Rend les objets de la chambre visables, une fois le sas ouvert. */
    fun unlock() {
        b.interactives.addAll(mine)
    }

    /** Le réservoir est plein : la jauge passe au vert. */
    fun setFilled() {
        val material = gauge.materials.get(0)
        material.set(ColorAttribute.createDiffuse(Color(0.1f, 0.8f, 0.3f, 1f)))
        material.set(ColorAttribute.createEmissive(0.05f, 0.5f, 0.15f, 1f))
    }

    fun dispose() {
        for (segment in segments) segment.dispose()
    }
}
