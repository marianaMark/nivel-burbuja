package com.example.nivelburbuja

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.math.min

class LevelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#F5F7FA")
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 8f
        color = Color.parseColor("#DDDDDD")
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.parseColor("#E0E6EB")
    }
    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#2196F3")
    }
    private val bubbleInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
        alpha = 140
    }

    // position in pixels (updated desde Activity)
    private var posX = 0f
    private var posY = 0f
    private var bubbleRadius = 30f

    // current tilt angle (magnitude) for drawing optional text/arc (no text here)
    private var tiltAngleDeg = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val radius = min(cx, cy) - 12f

        // background panel
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // outer ring
        canvas.drawCircle(cx, cy, radius, ringPaint)

        // grid: cross hair and concentric circles
        canvas.drawLine(cx - radius, cy, cx + radius, cy, gridPaint)
        canvas.drawLine(cx, cy - radius, cx, cy + radius, gridPaint)
        canvas.drawCircle(cx, cy, radius * 0.5f, gridPaint)
        canvas.drawCircle(cx, cy, radius * 0.25f, gridPaint)

        // ensure bubble inside ring
        val maxMove = radius - bubbleRadius - 6f
        val drawX = (cx + posX.coerceIn(-maxMove, maxMove))
        val drawY = (cy + posY.coerceIn(-maxMove, maxMove))

        // draw bubble (shadow)
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            setShadowLayer(8f, 2f, 4f, Color.parseColor("#22000000"))
        }
        setLayerType(LAYER_TYPE_SOFTWARE, shadowPaint)
        // outer colored bubble
        canvas.drawCircle(drawX, drawY, bubbleRadius, bubblePaint)
        // inner highlight
        canvas.drawCircle(drawX - bubbleRadius * 0.33f, drawY - bubbleRadius * 0.33f, bubbleRadius * 0.45f, bubbleInner)
    }

    /**
     * Actualiza la posición de la burbuja en coordenadas normalizadas [-1,1] (x,y).
     * x = rollNormalized, y = pitchNormalized
     */
    fun setNormalized(posXNorm: Float, posYNorm: Float, tiltAngle: Float) {
        // post processing: map normalized (-1..1) to pixels
        val radius = min(width, height) / 2f
        val maxMove = radius - bubbleRadius - 12f
        posX = posXNorm * maxMove
        posY = posYNorm * maxMove
        tiltAngleDeg = tiltAngle
        invalidate()
    }

    fun reset() {
        posX = 0f
        posY = 0f
        tiltAngleDeg = 0f
        invalidate()
    }

    fun setBubbleSizePx(px: Float) {
        bubbleRadius = px
    }
}
