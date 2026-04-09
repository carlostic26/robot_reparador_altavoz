package com.robotlimpiadorsonido.blogspot.utils

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object ToneGenerator {

    fun generateWavFile(context: Context, fileName: String, durationSeconds: Int, frequency: Double = 165.0): File {
        val file = File(context.cacheDir, fileName)
        if (file.exists()) return file

        val sampleRate = 44100
        val numSamples = sampleRate * durationSeconds
        val samples = ShortArray(numSamples)

        for (i in 0 until numSamples) {
            val angle = 2.0 * Math.PI * i * frequency / sampleRate
            samples[i] = (Math.sin(angle) * Short.MAX_VALUE * 0.8).toInt().toShort()
        }

        val dataSize = numSamples * 2
        val buffer = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray())
        buffer.putInt(36 + dataSize)
        buffer.put("WAVE".toByteArray())
        buffer.put("fmt ".toByteArray())
        buffer.putInt(16)
        buffer.putShort(1)
        buffer.putShort(1)
        buffer.putInt(sampleRate)
        buffer.putInt(sampleRate * 2)
        buffer.putShort(2)
        buffer.putShort(16)
        buffer.put("data".toByteArray())
        buffer.putInt(dataSize)
        for (s in samples) buffer.putShort(s)

        FileOutputStream(file).use { it.write(buffer.array()) }
        return file
    }
}
