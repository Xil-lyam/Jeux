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

/** Décor de la base : sol, murs, meubles. */
class PlanetBase {
    private val models = mutableListOf<Model>()
    private val instances = mutableListOf<ModelInstance>()
    val obstacles = mutableListOf<RectObstacle>()
    val interactives = mutableListOf<InteractiveObject>()
    private val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()

    init {
        val wall = Color(0.18f, 0.28f, 0.39f, 1f)
        val metal = Color(0.28f, 0.32f, 0.39f, 1f)
        val crate = Color(0.52f, 0.36f, 0.19f, 1f)
        addBox(0f, -0.2f, 0f, 16f, 0.4f, 16f, Color(0.16f, 0.19f, 0.24f, 1f), false)
        addBox(0f, 2f, -8f, 16f, 4f, 0.4f, wall, true)
        addBox(0f, 2f, 8f, 16f, 4f, 0.4f, wall, true)
        addBox(-8f, 2f, 0f, 0.4f, 4f, 16f, wall, true)
        addBox(8f, 2f, 0f, 0.4f, 4f, 16f, wall, true)
        addBox(0f, 0.65f, -3f, 2.4f, 1.3f, 0.8f, Color(0.12f, 0.42f, 0.55f, 1f), true,
            "Console", "L'ecran est noir : la base n'a plus de courant.")
        addBox(-4f, 0.65f, -1f, 1.4f, 1.3f, 1.2f, metal, true,
            "Casier", "Le casier est verrouille.")
        addBox(4f, 0.65f, -1f, 1.4f, 1.3f, 1.2f, metal, true,
            "Armoire technique", "Des cables arraches pendent a l'interieur.")
        addBox(-3f, 0.5f, 3f, 1f, 1f, 1f, crate, true,
            "Caisse", "Une caisse de materiel. Rien d'utile pour l'instant.")
        addBox(3f, 0.5f, 3f, 1f, 1f, 1f, crate, true,
            "Caisse", "Une caisse de materiel. Rien d'utile pour l'instant.")
        addBox(0f, 3.8f, 0f, 2f, 0.15f, 0.15f, Color.CYAN, false)
    }

    private fun addBox(
        x: Float, y: Float, z: Float, width: Float, height: Float, depth: Float,
        color: Color, collision: Boolean, label: String? = null, message: String = ""
    ) {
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
        if (label != null) {
            val pad = 0.06f
            val box = BoundingBox(
                Vector3(x - width / 2f - pad, y - height / 2f - pad, z - depth / 2f - pad),
                Vector3(x + width / 2f + pad, y + height / 2f + pad, z + depth / 2f + pad)
            )
            interactives.add(InteractiveObject(instance, box, label, message))
        }
    }

    fun render(batch: ModelBatch, environment: Environment, camera: Camera) {
        batch.begin(camera)
        for (instance in instances) batch.render(instance, environment)
        batch.end()
    }

    fun dispose() {
        for (model in models) model.dispose()
    }
}
