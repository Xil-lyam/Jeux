package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.VertexAttributes
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.Model
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder
import com.badlogic.gdx.math.Vector2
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
    private val texAttributes = (VertexAttributes.Usage.Position or VertexAttributes.Usage.Normal or
        VertexAttributes.Usage.TextureCoordinates).toLong()

    fun addBox(
        x: Float, y: Float, z: Float, width: Float, height: Float, depth: Float,
        color: Color, collision: Boolean, surface: Surface? = null
    ): ModelInstance {
        val model = if (surface == null) {
            ModelBuilder().createBox(
                width, height, depth,
                Material(ColorAttribute.createDiffuse(color)), attributes
            )
        } else {
            texturedBox(width, height, depth, color, surface)
        }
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
        color: Color, label: String, message: String, collision: Boolean = true,
        surface: Surface? = null
    ): InteractiveObject {
        val instance = addBox(x, y, z, width, height, depth, color, collision, surface)
        val pad = 0.06f
        val box = BoundingBox(
            Vector3(x - width / 2f - pad, y - height / 2f - pad, z - depth / 2f - pad),
            Vector3(x + width / 2f + pad, y + height / 2f + pad, z + depth / 2f + pad)
        )
        val obj = InteractiveObject(instance, box, label, message)
        interactives.add(obj)
        return obj
    }

    /** Boîte dont chaque face répète la texture à sa taille réelle (en mètres). */
    private fun texturedBox(w: Float, h: Float, d: Float, color: Color, s: Surface): Model {
        val material = Material(
            ColorAttribute.createDiffuse(color),
            TextureAttribute.createDiffuse(s.diffuse)
        )
        val glow = s.emissive
        if (glow != null) material.set(TextureAttribute.createEmissive(glow))
        val mb = ModelBuilder()
        mb.begin()
        val p = mb.part("box", GL20.GL_TRIANGLES, texAttributes, material)
        val hx = w / 2f
        val hy = h / 2f
        val hz = d / 2f
        face(p, Vector3(0f, 0f, 1f), Vector3(-hx, -hy, hz), Vector3(hx, -hy, hz), Vector3(hx, hy, hz), Vector3(-hx, hy, hz), w, h, s)
        face(p, Vector3(0f, 0f, -1f), Vector3(hx, -hy, -hz), Vector3(-hx, -hy, -hz), Vector3(-hx, hy, -hz), Vector3(hx, hy, -hz), w, h, s)
        face(p, Vector3(1f, 0f, 0f), Vector3(hx, -hy, hz), Vector3(hx, -hy, -hz), Vector3(hx, hy, -hz), Vector3(hx, hy, hz), d, h, s)
        face(p, Vector3(-1f, 0f, 0f), Vector3(-hx, -hy, -hz), Vector3(-hx, -hy, hz), Vector3(-hx, hy, hz), Vector3(-hx, hy, -hz), d, h, s)
        face(p, Vector3(0f, 1f, 0f), Vector3(-hx, hy, hz), Vector3(hx, hy, hz), Vector3(hx, hy, -hz), Vector3(-hx, hy, -hz), w, d, s)
        face(p, Vector3(0f, -1f, 0f), Vector3(-hx, -hy, -hz), Vector3(hx, -hy, -hz), Vector3(hx, -hy, hz), Vector3(-hx, -hy, hz), w, d, s)
        return mb.end()
    }

    private fun face(
        p: MeshPartBuilder, n: Vector3,
        bl: Vector3, br: Vector3, tr: Vector3, tl: Vector3,
        uLen: Float, vLen: Float, s: Surface
    ) {
        val u = uLen / s.tileW
        val v = vLen / s.tileH
        p.rect(vertex(bl, n, 0f, v), vertex(br, n, u, v), vertex(tr, n, u, 0f), vertex(tl, n, 0f, 0f))
    }

    private fun vertex(pos: Vector3, n: Vector3, u: Float, v: Float): MeshPartBuilder.VertexInfo {
        return MeshPartBuilder.VertexInfo().set(pos, n, null, Vector2(u, v))
    }

    fun dispose() {
        for (model in models) model.dispose()
    }
}
