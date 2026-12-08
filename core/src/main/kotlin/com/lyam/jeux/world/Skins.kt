package com.lyam.jeux.world

import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Une surface texturée : image de couleur, image lumineuse (néons) et taille réelle d'un carreau en mètres. */
class Surface(val diffuse: Texture, val emissive: Texture?, val tileW: Float, val tileH: Float) {
    /** Même image, mais étirée sur w x h mètres (pour les fenêtres, affiches...). */
    fun sized(w: Float, h: Float) = Surface(diffuse, emissive, w, h)
}

/** Textures dessinées par le code : panneaux blancs, néons cyan, bandes jaunes, sol à octogones, étoiles. */
class Skins {
    private val textures = mutableListOf<Texture>()

    val wall: Surface
    val floor: Surface
    val ceiling: Surface
    val crate: Surface
    val tech: Surface
    val window: Surface

    init {
        wall = load("01_wall_white_panel", 2.5f, 2.5f) ?: paintWall()
        floor = load("07_dark_hex_floor", 2f, 2f) ?: paintFloor()
        ceiling = load("21_ceiling_light", 2f, 2f, true) ?: paintCeiling()
        crate = load("25_supply_crates", 1f, 1f) ?: paintCrate()
        tech = load("13_holographic_console", 1f, 1f, true) ?: paintTech()
        window = load("19_space_window", 1f, 1f, true) ?: Surface(tex(stars()), tex(stars()), 1f, 1f)
    }

    private fun pix(w: Int, h: Int) = Pixmap(w, h, Pixmap.Format.RGBA8888)

    /** Charge assets/textures/<name>.png (mise en 512x512) ; null si absent : on garde alors le dessin du code. */
    private fun load(name: String, w: Float, h: Float, glow: Boolean = false): Surface? {
        return try {
            val src = Pixmap(com.badlogic.gdx.Gdx.files.internal("textures/$name.png"))
            val p = pix(512, 512)
            p.drawPixmap(src, 0, 0, src.width, src.height, 0, 0, 512, 512)
            src.dispose()
            val t = tex(p)
            Surface(t, if (glow) t else null, w, h)
        } catch (e: Exception) {
            null
        }
    }

    private fun tex(p: Pixmap): Texture {
        val t = Texture(p, true)
        t.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear)
        t.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat)
        p.dispose()
        textures.add(t)
        return t
    }

    private fun Pixmap.col(r: Float, g: Float, b: Float, a: Float = 1f) {
        setColor(r, g, b, a)
    }

    private fun fillPoly(p: Pixmap, pts: IntArray, cx: Int, cy: Int) {
        val n = pts.size / 2
        for (i in 0 until n) {
            val j = (i + 1) % n
            p.fillTriangle(cx, cy, pts[2 * i], pts[2 * i + 1], pts[2 * j], pts[2 * j + 1])
        }
    }

    private fun strokePoly(p: Pixmap, pts: IntArray) {
        val n = pts.size / 2
        for (i in 0 until n) {
            val j = (i + 1) % n
            p.drawLine(pts[2 * i], pts[2 * i + 1], pts[2 * j], pts[2 * j + 1])
            p.drawLine(pts[2 * i] + 1, pts[2 * i + 1] + 1, pts[2 * j] + 1, pts[2 * j + 1] + 1)
        }
    }

    private fun octagon(p: Pixmap, cx: Int, cy: Int, r: Int) {
        for (i in 0 until 8) {
            val a0 = PI / 4 * i + PI / 8
            val a1 = a0 + PI / 4
            p.fillTriangle(
                cx, cy,
                (cx + r * cos(a0)).toInt(), (cy + r * sin(a0)).toInt(),
                (cx + r * cos(a1)).toInt(), (cy + r * sin(a1)).toInt()
            )
        }
    }


    /** Grain de matière : chaque pixel varie un peu en luminosité, comme du métal ou de la peinture réels. */
    private fun grain(p: Pixmap, strength: Float, seed: Int) {
        val r = Random(seed)
        for (y in 0 until p.height) {
            for (x in 0 until p.width) {
                val c = p.getPixel(x, y)
                val n = 1f + (r.nextFloat() - 0.5f) * strength
                val rr = (((c ushr 24) and 0xFF) * n).toInt().coerceIn(0, 255)
                val gg = (((c ushr 16) and 0xFF) * n).toInt().coerceIn(0, 255)
                val bb = (((c ushr 8) and 0xFF) * n).toInt().coerceIn(0, 255)
                p.drawPixel(x, y, (rr shl 24) or (gg shl 16) or (bb shl 8) or (c and 0xFF))
            }
        }
    }

    /** Traînées de saleté et rayures : fines lignes sombres semi-transparentes. */
    private fun streaks(p: Pixmap, count: Int, seed: Int, vertical: Boolean) {
        val r = Random(seed)
        for (i in 0 until count) {
            val x = r.nextInt(p.width)
            val y = r.nextInt(p.height)
            val len = 20 + r.nextInt(90)
            p.col(0f, 0f, 0f, 0.05f + r.nextFloat() * 0.10f)
            if (vertical) p.drawLine(x, y, x, y + len) else p.drawLine(x, y, x + len, y)
        }
    }

    /** Ombre douce vers le bas (la saleté s'accumule près du sol). */
    private fun shade(p: Pixmap, fromY: Int, toY: Int, maxAlpha: Float) {
        for (y in fromY until toY) {
            p.col(0f, 0f, 0f, maxAlpha * (y - fromY) / (toY - fromY).toFloat())
            p.drawLine(0, y, p.width - 1, y)
        }
    }

    /** Mur : panneaux blancs à coins coupés, néon cyan, rivets, bande jaune et noire en bas (2 m x 4 m). */
    private fun paintWall(): Surface {
        val d = pix(256, 512)
        val e = pix(256, 512)
        d.col(0.84f, 0.86f, 0.89f); d.fill()
        e.col(0f, 0f, 0f); e.fill()
        d.col(0.30f, 0.33f, 0.38f); d.fillRectangle(0, 0, 256, 26)
        d.col(0.20f, 0.22f, 0.26f); d.fillRectangle(0, 26, 256, 3)
        val outer = intArrayOf(32, 50, 224, 50, 242, 68, 242, 418, 224, 436, 32, 436, 14, 418, 14, 68)
        d.col(0.91f, 0.93f, 0.96f)
        fillPoly(d, outer, 128, 243)
        d.col(0.50f, 0.54f, 0.60f)
        strokePoly(d, outer)
        d.col(0.72f, 0.75f, 0.80f)
        d.drawRectangle(36, 70, 184, 150)
        d.drawRectangle(36, 284, 184, 130)
        d.col(0.30f, 0.33f, 0.38f); d.fillRectangle(34, 242, 188, 26)
        d.col(0.75f, 0.97f, 1f); d.fillRectangle(40, 250, 176, 10)
        e.col(0.06f, 0.20f, 0.24f); e.fillRectangle(34, 242, 188, 26)
        e.col(0.40f, 0.95f, 1f); e.fillRectangle(40, 250, 176, 10)
        d.col(0.38f, 0.41f, 0.47f)
        for (pt in arrayOf(intArrayOf(24, 60), intArrayOf(232, 60), intArrayOf(24, 426), intArrayOf(232, 426))) {
            d.fillCircle(pt[0], pt[1], 3)
        }
        d.col(0.97f, 0.72f, 0.05f); d.fillRectangle(0, 466, 256, 8)
        for (y in 474 until 512) {
            for (x in 0 until 256) {
                if (((x + y) / 16) % 2 == 0) d.col(0.97f, 0.72f, 0.05f) else d.col(0.06f, 0.06f, 0.08f)
                d.drawPixel(x, y)
            }
        }
        d.col(0.45f, 0.48f, 0.54f)
        d.fillRectangle(0, 29, 2, 437)
        d.fillRectangle(254, 29, 2, 437)
        shade(d, 380, 466, 0.35f)
        streaks(d, 60, 11, true)
        streaks(d, 25, 12, false)
        grain(d, 0.12f, 1)
        return Surface(tex(d), tex(e), 2f, 4f)
    }

    /** Sol bleu nuit à nœuds octogonaux reliés par des lignes (2 m x 2 m). */
    private fun paintFloor(): Surface {
        val d = pix(256, 256)
        d.col(0.07f, 0.08f, 0.15f); d.fill()
        d.col(0.14f, 0.16f, 0.30f)
        for (o in 0..1) {
            d.drawLine(128 + o, 128, o, 0)
            d.drawLine(128 + o, 128, 256 + o, 0)
            d.drawLine(128 + o, 128, o, 256)
            d.drawLine(128 + o, 128, 256 + o, 256)
            d.drawLine(o, 0, o, 255)
            d.drawLine(0, o, 255, o)
        }
        val nodes = arrayOf(intArrayOf(0, 0), intArrayOf(256, 0), intArrayOf(0, 256), intArrayOf(256, 256), intArrayOf(128, 128))
        for (n in nodes) {
            d.col(0.22f, 0.24f, 0.46f); octagon(d, n[0], n[1], 22)
            d.col(0.30f, 0.32f, 0.58f); octagon(d, n[0], n[1], 13)
        }
        streaks(d, 40, 21, false)
        streaks(d, 40, 22, true)
        grain(d, 0.16f, 2)
        return Surface(tex(d), null, 2f, 2f)
    }

    /** Plafond gris clair avec un panneau lumineux cyan (2 m x 2 m). */
    private fun paintCeiling(): Surface {
        val d = pix(256, 256)
        val e = pix(256, 256)
        d.col(0.80f, 0.82f, 0.86f); d.fill()
        e.col(0f, 0f, 0f); e.fill()
        d.col(0.50f, 0.53f, 0.60f)
        d.fillRectangle(0, 0, 256, 3)
        d.fillRectangle(0, 0, 3, 256)
        d.col(0.30f, 0.33f, 0.38f); d.fillRectangle(52, 92, 152, 72)
        d.col(0.85f, 0.98f, 1f); d.fillRectangle(60, 100, 136, 56)
        e.col(0.08f, 0.22f, 0.26f); e.fillRectangle(52, 92, 152, 72)
        e.col(0.55f, 0.95f, 1f); e.fillRectangle(60, 100, 136, 56)
        streaks(d, 30, 31, true)
        grain(d, 0.10f, 3)
        return Surface(tex(d), tex(e), 2f, 2f)
    }

    /** Caisse métal bleu sombre, coins jaunes, barres lumineuses cyan (1 m x 1 m). */
    private fun paintCrate(): Surface {
        val d = pix(256, 256)
        val e = pix(256, 256)
        d.col(0.17f, 0.21f, 0.27f); d.fill()
        e.col(0f, 0f, 0f); e.fill()
        d.col(0.35f, 0.40f, 0.48f)
        d.drawRectangle(14, 14, 228, 228)
        d.drawRectangle(15, 15, 226, 226)
        d.drawRectangle(16, 16, 224, 224)
        d.col(0.95f, 0.70f, 0.05f)
        for (pt in arrayOf(intArrayOf(8, 8), intArrayOf(224, 8), intArrayOf(8, 224), intArrayOf(224, 224))) {
            d.fillRectangle(pt[0], pt[1], 24, 24)
        }
        d.col(0.35f, 0.90f, 1f)
        d.fillRectangle(40, 100, 176, 10)
        d.fillRectangle(40, 146, 176, 10)
        e.col(0.10f, 0.45f, 0.60f); e.drawRectangle(14, 14, 228, 228)
        e.col(0.30f, 0.85f, 1f)
        e.fillRectangle(40, 100, 176, 10)
        e.fillRectangle(40, 146, 176, 10)
        streaks(d, 30, 41, true)
        streaks(d, 30, 42, false)
        grain(d, 0.18f, 4)
        return Surface(tex(d), tex(e), 1f, 1f)
    }

    /** Armoires et consoles : métal gris bleu, voyants, petit écran de courbes (1 m x 1 m). */
    private fun paintTech(): Surface {
        val d = pix(256, 256)
        val e = pix(256, 256)
        d.col(0.20f, 0.24f, 0.31f); d.fill()
        e.col(0f, 0f, 0f); e.fill()
        d.col(0.09f, 0.11f, 0.15f)
        d.fillRectangle(0, 0, 256, 3)
        d.fillRectangle(0, 126, 256, 3)
        d.fillRectangle(0, 0, 3, 256)
        val random = Random(5)
        for (i in 0 until 6) {
            val cyan = i % 3 != 2
            val x = 32 + i * 34
            if (cyan) { d.col(0.4f, 0.95f, 1f); e.col(0.25f, 0.9f, 1f) } else { d.col(1f, 0.6f, 0.15f); e.col(1f, 0.5f, 0.1f) }
            d.fillCircle(x, 64, 6)
            e.fillCircle(x, 64, 6)
        }
        d.col(0.04f, 0.06f, 0.09f); d.fillRectangle(30, 150, 196, 90)
        e.col(0.02f, 0.08f, 0.10f); e.fillRectangle(30, 150, 196, 90)
        for (i in 0 until 12) {
            val h = 12 + random.nextInt(60)
            d.col(0.35f, 0.9f, 1f); d.fillRectangle(40 + i * 15, 232 - h, 9, h)
            e.col(0.25f, 0.8f, 0.95f); e.fillRectangle(40 + i * 15, 232 - h, 9, h)
        }
        streaks(d, 30, 51, true)
        grain(d, 0.14f, 5)
        return Surface(tex(d), tex(e), 1f, 1f)
    }

    /** Espace vu par un hublot : fond nuit, brume turquoise, étoiles. */
    private fun stars(): Pixmap {
        val p = pix(512, 256)
        val r = Random(3)
        p.col(0.01f, 0.03f, 0.06f); p.fill()
        for (i in 0 until 16) {
            p.col(0f, 0.45f, 0.50f, 0.05f)
            p.fillCircle(r.nextInt(512), r.nextInt(256), 40 + r.nextInt(60))
        }
        for (i in 0 until 180) {
            val s = 0.6f + r.nextFloat() * 0.4f
            p.col(s, s, 1f, 1f)
            val x = r.nextInt(512)
            val y = r.nextInt(256)
            p.drawPixel(x, y)
            if (r.nextInt(8) == 0) p.fillCircle(x, y, 1)
        }
        return p
    }

    fun dispose() {
        for (t in textures) t.dispose()
    }
}
