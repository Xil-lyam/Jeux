package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Camera
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Environment
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelBatch
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.math.collision.BoundingBox
import com.lyam.jeux.player.RectObstacle
import com.lyam.jeux.puzzles.CableColors

/** Décor de la base : sol, murs, meubles, voyants. */
class PlanetBase {
    private val models = mutableListOf<Model>()
    private val instances = mutableListOf<ModelInstance>()
    val obstacles = mutableListOf<RectObstacle>()
    val interactives = mutableListOf<InteractiveObject>()
    private val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()
    lateinit var console: InteractiveObject
    lateinit var cabinet: InteractiveObject
    private val screenMaterial: Material

    init {
        val wall = Color(0.18f, 0.28f, 0.39f, 1f)
        val metal = Color(0.28f, 0.32f, 0.39f, 1f)
        val crate = Color(0.52f, 0.36f, 0.19f, 1f)
        addBox(0f, -0.2f, 0f, 16f, 0.4f, 16f, Color(0.16f, 0.19f, 0.24f, 1f), false)
        addBox(0f, 2f, -8f, 16f, 4f, 0.4f, wall, true)
        addBox(0f, 2f, 8f, 16f, 4f, 0.4f, wall, true)
        addBox(-8f, 2f, 0f, 0.4f, 4f, 16f, wall, true)
        addBox(8f, 2f, 0f, 0.4f, 4f, 16f, wall, true)
        console = addObject(0f, 0.65f, -3f, 2.4f, 1.3f, 0.8f, Color(0.12f, 0.42f, 0.55f, 1f),
            "Console", "L'ecran est noir : la base n'a plus de courant.")
        addObject(-4f, 0.65f, -1f, 1.4f, 1.3f, 1.2f, metal,
            "Casier", "Le casier est verrouille.")
        cabinet = addObject(4f, 0.65f, -1f, 1.4f, 1.3f, 1.2f, metal,
            "Armoire technique", "Des cables arraches pendent a l'interieur.")
        addObject(-3f, 0.5f, 3f, 1f, 1f, 1f, crate,
            "Caisse", "Une caisse de materiel. Rien d'utile pour l'instant.")
        addObject(3f, 0.5f, 3f, 1f, 1f, 1f, crate,
            "Caisse", "Une caisse de materiel. Rien d'utile pour l'instant.")
        addBox(0f, 3.8f, 0f, 2f, 0.15f, 0.15f, Color.CYAN, false)
        val screen = addBox(0f, 0.95f, -2.57f, 1.6f, 0.5f, 0.04f, SCREEN_OFF, false)
        screenMaterial = screen.materials.get(0)
        addSchema()
    }

    /** Schéma électrique au mur du fond : quatre voyants colorés (indice de l'énigme 1). */
    private fun addSchema() {
        addObject(0f, 2.6f, -7.74f, 7.4f, 1.2f, 0.1f, Color(0.07f, 0.09f, 0.13f, 1f),
            "Schema electrique",
            "Quatre voyants colores. Les prises du coffret se lisent de gauche a droite.",
            false)
        for (i in 0 until 4) {
            val color = CableColors.colors[CableColors.solution[i]]
            addBox(-2.4f + 1.6f * i, 2.6f, -7.66f, 0.6f, 0.6f, 0.1f, color, false)
        }
    }

    /** Allume ou éteint l'écran de la console. */
    fun setPower(on: Boolean) {
        screenMaterial.set(ColorAttribute.createDiffuse(if (on) SCREEN_ON else SCREEN_OFF))
        if (on) {
            screenMaterial.set(ColorAttribute.createEmissive(0.1f, 0.8f, 0.6f, 1f))
        } else {
            screenMaterial.remove(ColorAttribute.Emissive)
        }
    }

    private fun addBox(
        x: Float, y: Float, z: Float, width: Float, height: Float, depth: Float,
        color: Color, collision: Boolean
    ): ModelInstance {
        val model = ModelBuilder().createBox(
            width, height, depth,
            Material(ColorAttribute.createDiffuse(color)), attributes
        )
        models.add(model)
        val instance = ModelInstance(model)
        instance.transform.setToTranslation(x, y, z)
        instances.add(instance)
        if (collision) {
            obstacles.add(RectObstacle(x, z, width / 2f + 0.12f, depth / 2f + 0.12f))
        }
        return instance
    }

    private fun addObject(
        x: Float, y: Float, z: Float, width: Float, height: Float, depth: Float,
        color: Color, label: String, message: String, collision: Boolean = true
    ): InteractiveObject {
        val instance = addBox(x, y, z, width, height, depth, color, collision)
        val pad = 0.06f
        val box = BoundingBox(
            Vector3(x - width / 2f - pad, y - height / 2f - pad, z - depth / 2f - pad),
            Vector3(x + width / 2f + pad, y + height / 2f + pad, z + depth / 2f + pad)
        )
        val obj = InteractiveObject(instance, box, label, message)
        interactives.add(obj)
        return obj
    }

    fun render(batch: ModelBatch, environment: Environment, camera: Camera) {
        batch.begin(camera)
        for (instance in instances) batch.render(instance, environment)
        batch.end()
    }

    fun dispose() {
        for (model in models) model.dispose()
    }

    private companion object {
        val SCREEN_OFF = Color(0.02f, 0.03f, 0.05f, 1f)
        val SCREEN_ON = Color(0.10f, 0.85f, 0.65f, 1f)
    }
}
