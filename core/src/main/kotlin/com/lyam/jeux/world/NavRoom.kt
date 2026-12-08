package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.lyam.jeux.puzzles.StarCode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Carte du ciel sur le mur sud (indice) et console de navigation sur le mur ouest. */
class NavRoom(private val b: WorldBuilder, skins: Skins) {
    val terminal: InteractiveObject
    private val screen: ModelInstance

    init {
        b.addObject(0f, 2.2f, 7.74f, 2.6f, 2.6f, 0.1f, Color(0.04f, 0.05f, 0.10f, 1f),
            "Carte du ciel", "Une carte du ciel : la constellation a retrouver est dessinee ici.", false)
        for (ring in 0 until 3) {
            val radius = StarCode.radii[ring]
            for (s in StarCode.stars[ring]) {
                val slot = (s + StarCode.target[ring]) % StarCode.SLOTS
                val angle = slot * (PI / 4).toFloat()
                // Vue depuis l'interieur, la droite de l'ecran est le cote -x.
                val x = -radius * cos(angle)
                val y = 2.2f + radius * sin(angle)
                val star = b.addBox(x, y, 7.66f, 0.14f, 0.14f, 0.06f, StarCode.colors[ring], false)
                star.materials.get(0).set(ColorAttribute.createEmissive(StarCode.colors[ring]))
            }
        }
        terminal = b.addObject(-7.5f, 0.6f, 0f, 0.5f, 1.2f, 1.6f, Color(0.9f, 0.95f, 1f, 1f),
            "Console de navigation", "Trois anneaux d'etoiles sont desalignes. Retrouve la constellation.", false,
            skins.tech)
        screen = b.addBox(-7.24f, 0.95f, 0f, 0.04f, 0.5f, 1.2f, Color(0.02f, 0.03f, 0.05f, 1f), false)
    }

    /** La trajectoire est calculée : l'écran de la console passe au vert. */
    fun setSolved() {
        val material = screen.materials.get(0)
        material.set(ColorAttribute.createDiffuse(Color(0.1f, 0.85f, 0.65f, 1f)))
        material.set(ColorAttribute.createEmissive(0.05f, 0.5f, 0.4f, 1f))
    }
}
