package Abdullah.and.monalisa

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import java.util.Random

class SparkleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val sparkles = mutableListOf<Sparkle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val random = Random()
    private val path = Path()

    // Configuration
    private val maxSparkles = 25

    private data class Sparkle(
        var x: Float,
        var y: Float,
        var size: Float,
        var alpha: Int, // 0 to 255
        var growing: Boolean,
        val speed: Int
    )

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        sparkles.clear()
        for (i in 0 until maxSparkles) {
            sparkles.add(createSparkle(w, h))
        }
    }

    private fun createSparkle(w: Int, h: Int): Sparkle {
        return Sparkle(
            x = random.nextFloat() * w,
            y = random.nextFloat() * h,
            size = (random.nextFloat() * 15f) + 8f,
            alpha = random.nextInt(100) + 20, // Low transparency as requested (max ~120/255)
            growing = random.nextBoolean(),
            speed = random.nextInt(3) + 2
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (sparkle in sparkles) {
            paint.color = Color.WHITE
            // Cap the alpha at ~100 to keep low transparency (soft, subtle background effect)
            val currentAlpha = (sparkle.alpha * 0.45f).toInt().coerceIn(0, 110)
            paint.alpha = currentAlpha

            // Draw a beautiful 4-pointed star / sparkle
            path.reset()
            val cx = sparkle.x
            val cy = sparkle.y
            val r = sparkle.size

            // 4-pointed star coordinates
            path.moveTo(cx, cy - r) // Top
            path.quadTo(cx, cy, cx + r, cy) // Top-Right curve
            path.quadTo(cx, cy, cx, cy + r) // Right-Bottom curve
            path.quadTo(cx, cy, cx - r, cy) // Bottom-Left curve
            path.quadTo(cx, cy, cx, cy - r) // Left-Top curve
            path.close()

            canvas.drawPath(path, paint)

            // Dynamic Twinkle Animation
            if (sparkle.growing) {
                sparkle.alpha += sparkle.speed
                if (sparkle.alpha >= 220) {
                    sparkle.growing = false
                }
            } else {
                sparkle.alpha -= sparkle.speed
                if (sparkle.alpha <= 20) {
                    sparkle.growing = true
                    // Reposition on fade out
                    sparkle.x = random.nextFloat() * width
                    sparkle.y = random.nextFloat() * height
                    sparkle.size = (random.nextFloat() * 15f) + 8f
                }
            }
        }

        // Keep animating
        postInvalidateOnAnimation()
    }
}
