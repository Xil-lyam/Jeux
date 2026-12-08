package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.math.collision.BoundingBox
import com.lyam.jeux.player.RectObstacle

/** Fabrique les boîtes du décor et garde la liste des instances, collisions et objets à viser. */
class WorldBuilder {
    val models = mutableListOf<Model>()
    val instances = mutableListOf<ModelInstance>()
    val obstacles = mutableListOf<RectObstacle>()
    val interactives = mutableListOf<InteractiveObject>()
    val attributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal).toLong()

    fun addBox(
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

    fun addObject(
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

    fun dispose() {
        for (model in models) model.dispose()
    }
}
