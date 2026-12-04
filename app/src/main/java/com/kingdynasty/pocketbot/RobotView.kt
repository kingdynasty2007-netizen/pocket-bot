// Purpose: Renders Pocket Bot's floating companion with a shaded, dimensional character style.
// Responsibility: Draws the robot face and runs a lightweight blink animation without a 3D engine.
package com.kingdynasty.pocketbot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.view.View

class RobotView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blinkHandler = Handler(Looper.getMainLooper())
    private var eyesClosed = false

    private val blinkRunnable = object : Runnable {
        override fun run() {
            eyesClosed = true
            invalidate()
            blinkHandler.postDelayed({
                eyesClosed = false
                invalidate()
                blinkHandler.postDelayed(this, BLINK_INTERVAL_MS)
            }, BLINK_DURATION_MS)
        }
    }

    init {
        contentDescription = "Pocket Bot floating 3D-style companion"
        // Soft shadow rendering is used for the character's depth and highlights.
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        blinkHandler.removeCallbacks(blinkRunnable)
        blinkHandler.postDelayed(blinkRunnable, BLINK_INTERVAL_MS)
    }

    override fun onDetachedFromWindow() {
        blinkHandler.removeCallbacksAndMessages(null)
        eyesClosed = false
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val scale = minOf(width / (100f * density), height / (104f * density))
        if (scale <= 0f) return

        canvas.save()
        canvas.translate((width - 100f * density * scale) / 2f, (height - 104f * density * scale) / 2f)
        canvas.scale(density * scale, density * scale)

        // Soft blue aura behind the companion.
        paint.shader = RadialGradient(
            50f, 54f, 49f,
            intArrayOf(0x553F72FF, 0x223F72FF, 0x003F72FF),
            floatArrayOf(0f, 0.62f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(50f, 54f, 49f, paint)
        paint.shader = null

        // Antenna stem and glowing tip.
        paint.color = 0xFF253E91.toInt()
        paint.strokeWidth = 4f
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(50f, 23f, 50f, 12f, paint)
        paint.shader = RadialGradient(
            47f, 8f, 8f,
            intArrayOf(0xFFFFFFFF.toInt(), 0xFF91B4FF.toInt(), 0xFF536DFE.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(50f, 8f, 6f, paint)
        paint.shader = null

        // Side ear pieces give the head a more sculpted silhouette.
        paint.color = 0xFF263E91.toInt()
        canvas.drawRoundRect(RectF(7f, 42f, 20f, 61f), 6f, 6f, paint)
        canvas.drawRoundRect(RectF(80f, 42f, 93f, 61f), 6f, 6f, paint)

        // Soft cast shadow under the head.
        paint.color = 0x66000000
        paint.setShadowLayer(7f, 0f, 5f, 0x66000000)
        canvas.drawOval(RectF(20f, 83f, 80f, 96f), paint)
        paint.clearShadowLayer()

        // Main shell: radial shading creates a rounded, dimensional surface.
        paint.shader = RadialGradient(
            33f, 31f, 83f,
            intArrayOf(0xFFB8D0FF.toInt(), 0xFF668CFF.toInt(), 0xFF344DAF.toInt()),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(14f, 20f, 86f, 82f), 23f, 23f, paint)
        paint.shader = null

        // Glossy highlight along the upper-left edge.
        paint.color = 0x66FFFFFF
        paint.strokeWidth = 2f
        paint.style = Paint.Style.STROKE
        canvas.drawArc(RectF(19f, 24f, 81f, 78f), 195f, 145f, false, paint)
        paint.style = Paint.Style.FILL

        // Dark inset face plate.
        paint.shader = RadialGradient(
            50f, 42f, 54f,
            intArrayOf(0xFF24314E.toInt(), 0xFF111827.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(23f, 35f, 77f, 69f), 14f, 14f, paint)
        paint.shader = null

        // Eyes and a small expressive smile.
        paint.color = 0xFFB9E7FF.toInt()
        if (eyesClosed) {
            paint.strokeWidth = 2.8f
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(34f, 50f, 43f, 50f, paint)
            canvas.drawLine(57f, 50f, 66f, 50f, paint)
        } else {
            paint.setShadowLayer(5f, 0f, 0f, 0xFF70D8FF.toInt())
            canvas.drawOval(RectF(34f, 44f, 43f, 56f), paint)
            canvas.drawOval(RectF(57f, 44f, 66f, 56f), paint)
            paint.clearShadowLayer()
        }

        paint.color = 0xFF8ADFFF.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.3f
        canvas.drawArc(RectF(43f, 51f, 57f, 63f), 15f, 150f, false, paint)
        paint.style = Paint.Style.FILL

        // Small lower body, tucked under the head.
        paint.shader = RadialGradient(
            50f, 79f, 22f,
            intArrayOf(0xFF8FB0FF.toInt(), 0xFF3D5DC4.toInt()),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(34f, 77f, 66f, 91f), 8f, 8f, paint)
        paint.shader = null
        paint.color = 0xFFB8D0FF.toInt()
        canvas.drawRoundRect(RectF(39f, 88f, 47f, 94f), 3f, 3f, paint)
        canvas.drawRoundRect(RectF(53f, 88f, 61f, 94f), 3f, 3f, paint)

        canvas.restore()
    }

    private companion object {
        const val BLINK_INTERVAL_MS = 4_000L
        const val BLINK_DURATION_MS = 140L
    }
}
