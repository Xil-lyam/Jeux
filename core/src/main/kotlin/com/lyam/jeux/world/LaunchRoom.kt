package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute

/** Mur ouest : deux affiches (indices), pupitre à interrupteurs et levier de lancement. */
class LaunchRoom(b: WorldBuilder, skins: Skins) {
    val panel: InteractiveObject
    val lever: InteractiveObject

    init {
        val paper = Color(0.85f, 0.80f, 0.65f, 1f)
        b.addObject(-7.74f, 2.6f, 4.5f, 0.1f, 1f, 1.6f, paper, "Affiche : Note du technicien",
            "NOTE : regler le GUIDAGE avant la PRESSION. ALLUMAGE toujours en dernier.", false)
        b.addObject(-7.74f, 2.6f, -4.5f, 0.1f, 1f, 1.6f, paper, "Affiche : Check-list",
            "CHECK-LIST : les MOTEURS juste apres la PRESSION.", false)
        panel = b.addObject(-7.5f, 0.6f, -4.5f, 0.5f, 1.2f, 1.6f, Color(0.9f, 0.95f, 1f, 1f),
            "Pupitre de lancement", "Quatre interrupteurs commandent le decollage.", false, skins.tech)
        b.addBox(-7.24f, 0.95f, -4.5f, 0.04f, 0.5f, 1.2f, Color(0.02f, 0.03f, 0.05f, 1f), false)
        lever = b.addObject(-7.5f, 0.8f, -6.6f, 0.3f, 1.6f, 0.3f, Color(0.5f, 0.1f, 0.1f, 1f),
            "Levier de lancement", "Le levier est bloque : la sequence n'est pas validee.", false)
    }

    /** La séquence est validée : le levier devient vert et se laisse tirer. */
    fun setLeverReady() {
        val material = lever.instance.materials.get(0)
        material.set(ColorAttribute.createDiffuse(Color(0.1f, 0.8f, 0.3f, 1f)))
        material.set(ColorAttribute.createEmissive(0.05f, 0.5f, 0.15f, 1f))
        lever.message = "Le levier est libere. Tire-le !"
    }
}
