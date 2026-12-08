package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Color
import com.lyam.jeux.player.RectObstacle
import kotlin.math.min

/** Le sas : une ouverture dans le mur est, une porte coulissante et une petite chambre. */
class Airlock(private val b: WorldBuilder, skins: Skins) {
    val door: InteractiveObject
    private val doorObstacle: RectObstacle
    private var opening = false
    private var doorZ = 3f

    val isOpening: Boolean get() = opening

    init {
        val wall = Color.WHITE
        b.addBox(8f, 2f, -3f, 0.4f, 4f, 10f, wall, true, skins.wall)
        b.addBox(8f, 2f, 6f, 0.4f, 4f, 4f, wall, true, skins.wall)
        b.addBox(8f, 3.5f, 3f, 0.4f, 1f, 2f, wall, false, skins.wall)
        door = b.addObject(8f, 1.5f, 3f, 0.3f, 3f, 2f, Color(0.85f, 0.95f, 1f, 1f),
            "Sas", "Le sas est ferme.", true, skins.tech)
        doorObstacle = b.obstacles.last()
        val yellow = Color(0.97f, 0.72f, 0.05f, 1f)
        b.addBox(8f, 1.5f, 1.93f, 0.6f, 3f, 0.14f, yellow, false)
        b.addBox(8f, 1.5f, 4.07f, 0.6f, 3f, 0.14f, yellow, false)
        b.addBox(8f, 3.07f, 3f, 0.6f, 0.14f, 2.28f, yellow, false)
        b.addBox(9.5f, -0.2f, 3f, 3f, 0.4f, 2f, Color.WHITE, false, skins.floor)
        b.addBox(9.7f, 4.1f, 3f, 3f, 0.2f, 2.4f, Color.WHITE, false, skins.ceiling)
        b.addBox(9.5f, 2f, 1.9f, 3f, 4f, 0.2f, wall, true, skins.wall)
        b.addBox(9.5f, 2f, 4.1f, 3f, 4f, 0.2f, wall, true, skins.wall)
        b.addBox(11.1f, 2f, 3f, 0.2f, 4f, 2.4f, wall, true, skins.wall)
    }

    /** Ouvre la porte : elle glisse dans le mur et ne bloque plus le passage. */
    fun open() {
        if (opening) return
        opening = true
        b.obstacles.remove(doorObstacle)
        b.interactives.remove(door)
    }

    fun update(delta: Float) {
        if (!opening || doorZ >= DOOR_END) return
        doorZ = min(DOOR_END, doorZ + 1.6f * delta)
        door.instance.transform.setToTranslation(8f, 1.5f, doorZ)
    }

    private companion object {
        const val DOOR_END = 5f
    }
}
