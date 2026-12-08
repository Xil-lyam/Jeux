package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g3d.Material
import com.badlogic.gdx.graphics.g3d.ModelInstance
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder

/** Dessine un chiffre à 7 segments avec de petites boîtes lumineuses (vu depuis +z). */
class SevenSegment(color: Color, attributes: Long) {
    private val horizontal = ModelBuilder().createBox(
        0.32f, 0.07f, 0.04f,
        Material(ColorAttribute.createDiffuse(color), ColorAttribute.createEmissive(color)),
        attributes
    )
    private val vertical = ModelBuilder().createBox(
        0.07f, 0.32f, 0.04f,
        Material(ColorAttribute.createDiffuse(color), ColorAttribute.createEmissive(color)),
        attributes
    )

    /** Construit les segments du chiffre, centré en (cx, cy, z). */
    fun build(digit: Int, cx: Float, cy: Float, z: Float): List<ModelInstance> {
        val result = ArrayList<ModelInstance>()
        for (ch in PATTERNS[digit]) {
            val pos = when (ch) {
                'a' -> 0f to 0.33f
                'g' -> 0f to 0f
                'd' -> 0f to -0.33f
                'f' -> -0.17f to 0.165f
                'b' -> 0.17f to 0.165f
                'e' -> -0.17f to -0.165f
                else -> 0.17f to -0.165f
            }
            val horiz = ch == 'a' || ch == 'g' || ch == 'd'
            val instance = ModelInstance(if (horiz) horizontal else vertical)
            instance.transform.setToTranslation(cx + pos.first, cy + pos.second, z)
            result.add(instance)
        }
        return result
    }

    fun dispose() {
        horizontal.dispose()
        vertical.dispose()
    }

    private companion object {
        val PATTERNS = arrayOf(
            "abcdef", "bc", "abdeg", "abcdg", "bcfg",
            "acdfg", "acdefg", "abc", "abcdefg", "abcdfg"
        )
    }
}
