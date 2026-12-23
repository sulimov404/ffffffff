package com.addonstudio.ai.generator

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import java.io.ByteArrayOutputStream
import kotlin.random.Random

data class PixelArtSpec(
    val archetype: String,
    val primaryColor: String,
    val secondaryColor: String,
    val size: Int = 16
)

class PixelArtGenerator {
    fun generate(spec: PixelArtSpec): Bitmap {
        val base = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(base)
        canvas.drawColor(Color.TRANSPARENT)
        val primary = parseColor(spec.primaryColor, Color.CYAN)
        val secondary = parseColor(spec.secondaryColor, Color.DKGRAY)
        val random = Random(spec.archetype.hashCode() + spec.primaryColor.hashCode())

        when (spec.archetype.lowercase()) {
            "ore" -> drawOre(canvas, primary, secondary, random)
            "block" -> drawBlock(canvas, primary, secondary)
            "ingot" -> drawIngot(canvas, primary, secondary)
            "sword" -> drawSword(canvas, primary, secondary)
            "pickaxe" -> drawPickaxe(canvas, primary, secondary)
            "helmet", "chestplate", "leggings", "boots" ->
                drawArmor(canvas, spec.archetype.lowercase(), primary, secondary)
            "staff" -> drawStaff(canvas, primary, secondary)
            "spawn_egg" -> drawSpawnEgg(canvas, primary, secondary)
            else -> drawCreature(canvas, primary, secondary, random)
        }

        if (spec.size == 16) return base
        val scaled = Bitmap.createBitmap(spec.size, spec.size, Bitmap.Config.ARGB_8888)
        val scaledCanvas = Canvas(scaled)
        scaledCanvas.drawBitmap(
            base,
            null,
            Rect(0, 0, spec.size, spec.size),
            Paint().apply { isFilterBitmap = false; isAntiAlias = false }
        )
        base.recycle()
        return scaled
    }

    fun encodePng(bitmap: Bitmap): ByteArray = ByteArrayOutputStream().use { output ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        output.toByteArray()
    }

    fun drawNearest(canvas: Canvas, bitmap: Bitmap, destination: Rect) {
        canvas.drawBitmap(
            bitmap,
            null,
            destination,
            Paint().apply { isFilterBitmap = false; isAntiAlias = false }
        )
    }

    private fun drawOre(canvas: Canvas, primary: Int, secondary: Int, random: Random) {
        rect(canvas, 0, 0, 16, 16, Color.rgb(105, 112, 120))
        rect(canvas, 0, 0, 16, 1, Color.rgb(55, 65, 81))
        rect(canvas, 0, 15, 16, 1, Color.rgb(55, 65, 81))
        repeat(14) {
            val x = random.nextInt(2, 14)
            val y = random.nextInt(2, 14)
            rect(canvas, x, y, 2, 2, if (random.nextBoolean()) primary else secondary)
        }
        rect(canvas, 3, 3, 3, 2, Color.WHITE)
    }

    private fun drawBlock(canvas: Canvas, primary: Int, secondary: Int) {
        rect(canvas, 0, 0, 16, 16, primary)
        rect(canvas, 0, 0, 16, 2, secondary)
        rect(canvas, 0, 0, 2, 16, secondary)
        rect(canvas, 2, 2, 12, 1, Color.WHITE)
        rect(canvas, 3, 5, 4, 4, secondary)
        rect(canvas, 10, 10, 3, 3, secondary)
    }

    private fun drawIngot(canvas: Canvas, primary: Int, secondary: Int) {
        rect(canvas, 3, 5, 10, 2, secondary)
        rect(canvas, 2, 7, 12, 4, primary)
        rect(canvas, 4, 11, 8, 2, secondary)
        rect(canvas, 4, 7, 7, 1, Color.WHITE)
    }

    private fun drawSword(canvas: Canvas, primary: Int, secondary: Int) {
        for (i in 2..11) {
            rect(canvas, i, 13 - i, 2, 2, primary)
            if (i < 9) rect(canvas, i + 1, 12 - i, 1, 1, Color.WHITE)
        }
        rect(canvas, 2, 10, 6, 2, secondary)
        rect(canvas, 1, 12, 3, 3, Color.rgb(139, 90, 43))
        rect(canvas, 0, 14, 2, 2, Color.rgb(75, 45, 20))
    }

    private fun drawPickaxe(canvas: Canvas, primary: Int, secondary: Int) {
        for (i in 3..12) rect(canvas, i, 14 - i, 2, 2, Color.rgb(139, 90, 43))
        rect(canvas, 2, 2, 12, 3, primary)
        rect(canvas, 1, 4, 4, 3, secondary)
        rect(canvas, 11, 4, 4, 3, secondary)
        rect(canvas, 4, 2, 8, 1, Color.WHITE)
    }

    private fun drawArmor(canvas: Canvas, slot: String, primary: Int, secondary: Int) {
        when (slot) {
            "helmet" -> {
                rect(canvas, 3, 3, 10, 7, primary)
                rect(canvas, 2, 5, 2, 5, secondary)
                rect(canvas, 12, 5, 2, 5, secondary)
                rect(canvas, 5, 7, 6, 2, Color.rgb(20, 30, 35))
            }
            "chestplate" -> {
                rect(canvas, 3, 3, 10, 9, primary)
                rect(canvas, 1, 4, 3, 6, secondary)
                rect(canvas, 12, 4, 3, 6, secondary)
                rect(canvas, 6, 5, 4, 5, secondary)
            }
            "leggings" -> {
                rect(canvas, 3, 3, 10, 4, primary)
                rect(canvas, 3, 7, 4, 6, primary)
                rect(canvas, 9, 7, 4, 6, primary)
                rect(canvas, 7, 7, 2, 3, secondary)
            }
            else -> {
                rect(canvas, 3, 8, 4, 5, primary)
                rect(canvas, 9, 8, 4, 5, primary)
                rect(canvas, 2, 12, 5, 2, secondary)
                rect(canvas, 9, 12, 5, 2, secondary)
            }
        }
    }

    private fun drawStaff(canvas: Canvas, primary: Int, secondary: Int) {
        for (i in 4..13) rect(canvas, i, 15 - i, 2, 2, Color.rgb(107, 66, 38))
        rect(canvas, 2, 1, 6, 6, secondary)
        rect(canvas, 3, 2, 4, 4, primary)
        rect(canvas, 4, 2, 2, 2, Color.WHITE)
    }

    private fun drawSpawnEgg(canvas: Canvas, primary: Int, secondary: Int) {
        canvas.drawOval(
            android.graphics.RectF(2f, 2f, 14f, 14f),
            Paint().apply { color = secondary; isAntiAlias = false }
        )
        canvas.drawOval(
            android.graphics.RectF(4f, 4f, 12f, 12f),
            Paint().apply { color = primary; isAntiAlias = false }
        )
        rect(canvas, 6, 5, 2, 2, Color.WHITE)
        rect(canvas, 9, 9, 2, 2, Color.WHITE)
    }

    private fun drawCreature(canvas: Canvas, primary: Int, secondary: Int, random: Random) {
        rect(canvas, 2, 3, 12, 11, primary)
        rect(canvas, 2, 3, 12, 2, secondary)
        rect(canvas, 4, 6, 3, 3, Color.WHITE)
        rect(canvas, 9, 6, 3, 3, Color.WHITE)
        rect(canvas, 5, 7, 1, 1, Color.BLACK)
        rect(canvas, 10, 7, 1, 1, Color.BLACK)
        repeat(8) {
            rect(canvas, random.nextInt(3, 13), random.nextInt(10, 14), 1, 1, secondary)
        }
    }

    private fun rect(canvas: Canvas, x: Int, y: Int, width: Int, height: Int, color: Int) {
        canvas.drawRect(x.toFloat(), y.toFloat(), (x + width).toFloat(), (y + height).toFloat(), paint(color))
    }

    private fun paint(color: Int) = Paint().apply {
        this.color = color
        isAntiAlias = false
        style = Paint.Style.FILL
    }

    private fun parseColor(value: String, fallback: Int): Int = runCatching {
        Color.parseColor(value)
    }.getOrDefault(fallback)
}
