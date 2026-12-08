package com.lyam.jeux.audio

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Fabrique des sons en code : bips, glissandos et grondements, puis les emballe en WAV. */
object ToneMaker {
    const val RATE = 22050

    /** Son pur dont la hauteur passe de `from` à `to` (en Hz). */
    fun sweep(from: Float, to: Float, seconds: Float): ShortArray {
        val count = (RATE * seconds).toInt()
        var phase = 0f
        return ShortArray(count) { i ->
            val t = i.toFloat() / count
            phase += (2.0 * PI * (from + (to - from) * t) / RATE).toFloat()
            val fade = min(1f, (1f - t) * seconds / 0.05f)
            (sin(phase) * fade * 0.5f * 32767f).toInt().toShort()
        }
    }

    /** Grondement grave : du bruit adouci, avec entrée et sortie progressives. */
    fun rumble(seconds: Float, gain: Float): ShortArray {
        val count = (RATE * seconds).toInt()
        val random = Random(3)
        var low = 0f
        return ShortArray(count) { i ->
            val t = i.toFloat() / count
            low += 0.05f * (random.nextFloat() * 2f - 1f - low)
            val fade = min(min(1f, t * seconds / 0.3f), min(1f, (1f - t) * seconds / 0.5f))
            (low * 8f * gain * fade * 32767f).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    /** Emballe les échantillons (mono, 16 bits) dans un fichier WAV. */
    fun wav(samples: ShortArray): ByteArray {
        val data = samples.size * 2
        val buffer = ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray())
        buffer.putInt(36 + data)
        buffer.put("WAVE".toByteArray())
        buffer.put("fmt ".toByteArray())
        buffer.putInt(16)
        buffer.putShort(1.toShort())
        buffer.putShort(1.toShort())
        buffer.putInt(RATE)
        buffer.putInt(RATE * 2)
        buffer.putShort(2.toShort())
        buffer.putShort(16.toShort())
        buffer.put("data".toByteArray())
        buffer.putInt(data)
        for (sample in samples) buffer.putShort(sample)
        return buffer.array()
    }
}
