// Purpose: Draws Pocket Bot's Friendly Tech mascot as a floating Android overlay.
// Responsibility: Renders the blue scarf, expressive face, soft lighting, and lightweight hover animation.
package com.kingdynasty.pocketbot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import kotlin.math.sin

class RobotView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val animationHandler = Handler(Looper.getMainLooper())
    private var eyesClosed = false
    private var startedAt = 0L

    private val animationTick = object : Runnable {
        override fun run() {
            invalidate()
            animationHandler.postDelayed(this, FRAME_DELAY_MS)
        }
    }

    private val blink = object : Runnable {
        override fun run() {
            eyesClosed = true
            invalidate()
            animationHandler.postDelayed({
                eyesClosed = false
                invalidate()
                animationHandler.postDelayed(this, BLINK_INTERVAL_MS)
            }, BLINK_DURATION_MS)
        }
    }

    init {
        contentDescription = "Pocket Bot floating companion wearing a blue scarf"
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startedAt = SystemClock.uptimeMillis()
        animationHandler.removeCallbacks(animationTick)
        animationHandler.removeCallbacks(blink)
        animationHandler.post(animationTick)
        animationHandler.postDelayed(blink, BLINK_INTERVAL_MS)
    }

    override fun onDetachedFromWindow() {
        animationHandler.removeCallbacksAndMessages(null)
        eyesClosed = false
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val scale = minOf(width / (112f * density), height / (116f * density))
        if (scale <= 0f) return

        val elapsed = (SystemClock.uptimeMillis() - startedAt) / 1000f
        val hover = sin(elapsed * 2.1f) * 3.2f

        canvas.save()
        canvas.translate(
            (width - 112f * density * scale) / 2f,
            (height - 116f * density * scale) / 2f + hover * density * scale
        )
        canvas.scale(density * scale, density * scale)

        // Diffused blue aura keeps the character visible against varied app backgrounds.
        paint.shader = RadialGradient(
            56f, 54f, 55f,
            intArrayOf(0x554C8DFF, 0x223C6DFF, 0x003C6DFF),
            floatArrayOf(0f, 0.62f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(56f, 55f, 55f, paint)
        paint.shader = null

        // Soft hover shadow; the mascot has no wheels or rolling base.
        paint.shader = RadialGradient(
            56f, 104f, 31f,
            intArrayOf(0x66527CFF, 0x223C5DCE, 0x003C5DCE),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(RectF(25f, 97f, 87f, 111f), paint)
        paint.shader = null

        // Antenna and luminous tip.
        paint.color = 0xFF3556B5.toInt()
        paint.strokeWidth = 3.2f
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(56f, 17f, 56f, 8f, paint)
        paint.shader = RadialGradient(
            54f, 6f, 7f,
            intArrayOf(0xFFFFFFFF.toInt(), 0xFF9EDBFF.toInt(), 0xFF438CFF.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(56f, 6f, 5.2f, paint)
        paint.shader = null

        // Side ear modules.
        paint.shader = RadialGradient(
            18f, 48f, 17f,
            intArrayOf(0xFFBDEBFF.toInt(), 0xFF3D76E8.toInt(), 0xFF173B91.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(4f, 36f, 23f, 65f), 9f, 9f, paint)
        canvas.drawRoundRect(RectF(89f, 36f, 108f, 65f), 9f, 9f, paint)
        paint.shader = null
        paint.color = 0xFF62D9FF.toInt()
        canvas.drawRoundRect(RectF(8f, 43f, 12f, 58f), 2f, 2f, paint)
        canvas.drawRoundRect(RectF(100f, 43f, 104f, 58f), 2f, 2f, paint)

        // Rounded head shell with cool highlights.
        paint.shader = RadialGradient(
            35f, 25f, 91f,
            intArrayOf(0xFFFFFFFF.toInt(), 0xFFC9E5FF.toInt(), 0xFF7198F4.toInt(), 0xFF344FAD.toInt()),
            floatArrayOf(0f, 0.25f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(14f, 15f, 98f, 82f), 27f, 27f, paint)
        paint.shader = null
        paint.color = 0x77FFFFFF
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawArc(RectF(20f, 19f, 92f, 77f), 198f, 135f, false, paint)
        paint.style = Paint.Style.FILL

        // Deep glossy face plate.
        paint.shader = RadialGradient(
            56f, 42f, 57f,
            intArrayOf(0xFF26385D.toInt(), 0xFF101A32.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(24f, 29f, 88f, 69f), 18f, 18f, paint)
        paint.shader = null

        // Floating body, tucked under the scarf.
        paint.shader = RadialGradient(
            43f, 78f, 40f,
            intArrayOf(0xFFE5F5FF.toInt(), 0xFF8EB9FF.toInt(), 0xFF4769C9.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(35f, 73f, 77f, 103f), 15f, 15f, paint)
        paint.shader = null

        // Small arms make the character feel animated without adding wheels or feet.
        paint.color = 0xFF9EC7FF.toInt()
        canvas.drawRoundRect(RectF(24f, 78f, 37f, 94f), 6f, 6f, paint)
        canvas.drawRoundRect(RectF(75f, 78f, 88f, 94f), 6f, 6f, paint)
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(30f, 91f, 3f, paint)
        canvas.drawCircle(82f, 91f, 3f, paint)

        // Signature blue scarf: collar plus a pair of soft tails flowing to the side.
        paint.shader = RadialGradient(
            53f, 76f, 39f,
            intArrayOf(0xFF8FE8FF.toInt(), 0xFF249BFF.toInt(), 0xFF1755D7.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(34f, 69f, 78f, 82f), 6f, 6f, paint)
        canvas.drawRoundRect(RectF(65f, 76f, 78f, 98f), 5f, 5f, paint)
        canvas.drawRoundRect(RectF(76f, 79f, 103f, 86f), 4f, 4f, paint)
        paint.shader = null
        paint.color = 0xFFB7F2FF.toInt()
        canvas.drawLine(80f, 82f, 99f, 82f, paint)

        // Chest emblem.
        paint.color = 0xFF173F9F.toInt()
        canvas.drawCircle(56f, 91f, 7f, paint)
        paint.color = 0xFF78E7FF.toInt()
        canvas.drawCircle(56f, 91f, 3.5f, paint)

        // Bright cyan eyes and a small smile; blink animation is intentionally subtle.
        paint.color = 0xFF8BEAFF.toInt()
        if (eyesClosed) {
            paint.strokeWidth = 3f
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(39f, 49f, 48f, 49f, paint)
            canvas.drawLine(64f, 49f, 73f, 49f, paint)
        } else {
            paint.setShadowLayer(6f, 0f, 0f, 0xFF32CFFF.toInt())
            canvas.drawOval(RectF(39f, 41f, 48f, 55f), paint)
            canvas.drawOval(RectF(64f, 41f, 73f, 55f), paint)
            paint.clearShadowLayer()
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.4f
        canvas.drawArc(RectF(48f, 49f, 64f, 62f), 12f, 156f, false, paint)
        paint.style = Paint.Style.FILL

        canvas.restore()
    }

    private companion object {
        const val FRAME_DELAY_MS = 48L
        const val BLINK_INTERVAL_MS = 4_200L
        const val BLINK_DURATION_MS = 150L
    }
}
