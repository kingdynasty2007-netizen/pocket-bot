// Purpose: Draws Pocket Bot's on-screen robot companion and its small status panel.
// Responsibility: Renders the robot face and toggles the panel without handling window management.
package com.kingdynasty.pocketbot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

class RobotView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var panelVisible = false

    init {
        contentDescription = "Pocket Bot floating companion"
    }

    fun togglePanel() {
        panelVisible = !panelVisible
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val centerX = width / 2f
        val robotCenterY = 68f * density

        // Antenna.
        paint.color = 0xFF536DFE.toInt()
        paint.strokeWidth = 4f * density
        canvas.drawLine(
            centerX, robotCenterY - 28f * density,
            centerX, robotCenterY - 42f * density, paint
        )
        canvas.drawCircle(centerX, robotCenterY - 46f * density, 5f * density, paint)

        // Robot head.
        paint.color = 0xFF536DFE.toInt()
        canvas.drawRoundRect(
            RectF(
                centerX - 39f * density, robotCenterY - 28f * density,
                centerX + 39f * density, robotCenterY + 30f * density
            ),
            19f * density, 19f * density, paint
        )

        // Face.
        paint.color = 0xFFFFFFFF.toInt()
        canvas.drawCircle(centerX - 14f * density, robotCenterY - 2f * density, 5f * density, paint)
        canvas.drawCircle(centerX + 14f * density, robotCenterY - 2f * density, 5f * density, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f * density
        canvas.drawArc(
            RectF(
                centerX - 11f * density, robotCenterY + 1f * density,
                centerX + 11f * density, robotCenterY + 17f * density
            ),
            15f, 150f, false, paint
        )
        paint.style = Paint.Style.FILL

        if (panelVisible) {
            paint.color = 0xEE202536.toInt()
            canvas.drawRoundRect(
                RectF(12f * density, 126f * density, width - 12f * density, 184f * density),
                14f * density, 14f * density, paint
            )
            paint.color = 0xFFFFFFFF.toInt()
            paint.textSize = 12f * density
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("Pocket Bot is awake", centerX, 149f * density, paint)
            paint.textSize = 10f * density
            canvas.drawText("Notes and timer are next", centerX, 168f * density, paint)
        }
    }
}
