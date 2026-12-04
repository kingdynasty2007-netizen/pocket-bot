// Purpose: Draws Pocket Bot's floating robot companion.
// Responsibility: Renders the robot face and runs a gentle four-second blink cycle.
package com.kingdynasty.pocketbot

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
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
       contentDescription = "Pocket Bot floating companion"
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
       val centerX = width / 2f
       val robotCenterY = 51f * density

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

       // Face and blinking eyes.
       paint.color = 0xFFFFFFFF.toInt()
       if (eyesClosed) {
           paint.strokeWidth = 2.5f * density
           canvas.drawLine(
               centerX - 20f * density, robotCenterY - 2f * density,
               centerX - 8f * density, robotCenterY - 2f * density, paint
           )
           canvas.drawLine(
               centerX + 8f * density, robotCenterY - 2f * density,
               centerX + 20f * density, robotCenterY - 2f * density, paint
           )
       } else {
           canvas.drawCircle(centerX - 14f * density, robotCenterY - 2f * density, 5f * density, paint)
           canvas.drawCircle(centerX + 14f * density, robotCenterY - 2f * density, 5f * density, paint)
       }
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
   }

   private companion object {
       const val BLINK_INTERVAL_MS = 4_000L
       const val BLINK_DURATION_MS = 140L
   }
}
