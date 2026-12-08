package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute

/** Décor de la base : salle, console, meubles, sas et mur d'indices. */
class PlanetBase {
    private val builder = WorldBuilder()
    val obstacles = builder.obstacles
    val interactives = builder.interactives
    val airlock: Airlock
    val tank: TankRoom
    val nav: NavRoom
    val launch: LaunchRoom
    val console: InteractiveObject
    val cabinet: InteractiveObject
    private val clues: ClueWall
    private val screenMaterial: Material

    var powered = false
        private set

    init {
        val wall = Color(0.18f, 0.28f, 0.39f, 1f)
        val metal = Color(0.28f, 0.32f, 0.39f, 1f)
        val crate = Color(0.52f, 0.36f, 0.19f, 1f)
        builder.addBox(0f, -0.2f, 0f, 16f, 0.4f, 16f, Color(0.16f, 0.19f, 0.24f, 1f), false)
        builder.addBox(0f, 2f, -8f, 16f, 4f, 0.4f, wall, true)
        builder.addBox(0f, 2f, 8f, 16f, 4f, 0.4f, wall, true)
        builder.addBox(-8f, 2f, 0f, 0.4f, 4f, 16f, wall, true)
        airlock = Airlock(builder)
        tank = TankRoom(builder)
        nav = NavRoom(builder)
        launch = LaunchRoom(builder)
        console = builder.addObject(0f, 0.65f, -3f, 2.4f, 1.3f, 0.8f,
            Color(0.12f, 0.42f, 0.55f, 1f),
            "Console", "L'ecran est noir : la base n'a plus de courant.")
        builder.addObject(-4f, 0.65f, -1f, 1.4f, 1.3f, 1.2f, metal,
            "Casier", "Le casier est verrouille.")
        cabinet = builder.addObject(4f, 0.65f, -1f, 1.4f, 1.3f, 1.2f, metal,
            "Armoire technique", "Des cables arraches pendent a l'interieur.")
        builder.addObject(-3f, 0.5f, 3f, 1f, 1f, 1f, crate,
            "Caisse", "Une caisse de materiel. Rien d'utile pour l'instant.")
        builder.addObject(3f, 0.5f, 3f, 1f, 1f, 1f, crate,
            "Caisse", "Une caisse de materiel. Rien d'utile pour l'instant.")
        builder.addBox(0f, 3.8f, 0f, 2f, 0.15f, 0.15f, Color.CYAN, false)
        val screen = builder.addBox(0f, 0.95f, -2.57f, 1.6f, 0.5f, 0.04f, SCREEN_OFF, false)
        screenMaterial = screen.materials.get(0)
        clues = ClueWall(builder)
    }

    /** Allume ou éteint l'écran de la console et les écrans à chiffres. */
    fun setPower(on: Boolean) {
        powered = on
        screenMaterial.set(ColorAttribute.createDiffuse(if (on) SCREEN_ON else SCREEN_OFF))
        if (on) {
            screenMaterial.set(ColorAttribute.createEmissive(0.1f, 0.8f, 0.6f, 1f))
        } else {
            screenMaterial.remove(ColorAttribute.Emissive)
        }
    }

    fun update(delta: Float) {
        airlock.update(delta)
    }

    fun render(batch: ModelBatch, environment: Environment, camera: Camera) {
        batch.begin(camera)
        for (instance in builder.instances) batch.render(instance, environment)
        for (instance in tank.digitInstances) batch.render(instance, environment)
        if (powered) {
            for (instance in clues.digitInstances) batch.render(instance, environment)
        }
        batch.end()
    }

    fun dispose() {
        builder.dispose()
        clues.dispose()
        tank.dispose()
    }

    private companion object {
        val SCREEN_OFF = Color(0.02f, 0.03f, 0.05f, 1f)
        val SCREEN_ON = Color(0.10f, 0.85f, 0.65f, 1f)
    }
}
