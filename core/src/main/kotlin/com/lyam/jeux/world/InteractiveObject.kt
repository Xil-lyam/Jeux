package com.lyam.jeux.world

import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.math.collision.BoundingBox

/** Objet que le joueur peut viser puis utiliser avec le bouton Agir. */
class InteractiveObject(
    val instance: ModelInstance,
    val bounds: BoundingBox,
    val label: String,
    var message: String
) {
    /** Action au moment d'Agir. Si elle est nulle, on affiche simplement le message. */
    var onUse: (() -> Unit)? = null

    private val material = instance.materials.get(0)
    private var lit = false

    /** Allume ou éteint la surbrillance de l'objet. */
    fun setHighlighted(on: Boolean) {
        if (on == lit) return
        lit = on
        if (on) {
            material.set(ColorAttribute.createEmissive(0f, 0.30f, 0.40f, 1f))
        } else {
            material.remove(ColorAttribute.Emissive)
        }
    }
}
