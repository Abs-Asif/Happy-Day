package Abdullah.and.monalisa

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.Gravity
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.FrameLayout
import android.widget.TextView

class CalendarDayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.RED
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.RED
        style = Paint.Style.FILL
    }

    var isSelectedDay = false
    var isToday = false
    var isFriday = false
    var hasPeriod = false
    var pillCount = 0 // 0, 1, 2
    var sexCount = 0 // 0, 1, 2, 3, 4 (>=4 is +infinity)

    val textView: TextView

    init {
        setWillNotDraw(false)
        textView = TextView(context).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.BLACK)
            // Use Ador font if possible
            try {
                typeface = resources.getFont(R.font.li_ador_noirrit_regular)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        val params = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        addView(textView, params)
    }

    fun setDayText(text: String) {
        textView.text = text
    }

    fun startPulseAnimation() {
        // Clear previous animation
        clearAnimation()
        val pulse = ScaleAnimation(
            1.0f, 1.15f, 1.0f, 1.15f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 1000
            repeatMode = Animation.REVERSE
            repeatCount = Animation.INFINITE
        }
        startAnimation(pulse)
    }

    fun stopPulseAnimation() {
        clearAnimation()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()

        // Draw selected background border / marker
        if (isSelectedDay) {
            val selectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = context.getColor(R.color.accent)
                style = Paint.Style.STROKE
                strokeWidth = 5f
            }
            canvas.drawCircle(w / 2f, h / 2f, Math.min(w, h) / 2.3f, selectPaint)
        }

        // Draw period border outline
        if (hasPeriod) {
            val periodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.RED
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }
            // Draw a rounded rectangle around the entire cell
            val rect = RectF(6f, 6f, w - 6f, h - 6f)
            canvas.drawRoundRect(rect, 12f, 12f, periodPaint)
        }

        // Draw pill dots on top of the date number
        if (pillCount > 0) {
            val dotRadius = 6f
            val dotY = h * 0.18f
            if (pillCount == 1) {
                canvas.drawCircle(w / 2f, dotY, dotRadius, dotPaint)
            } else if (pillCount >= 2) {
                canvas.drawCircle(w / 2f - 10f, dotY, dotRadius, dotPaint)
                canvas.drawCircle(w / 2f + 10f, dotY, dotRadius, dotPaint)
            }
        }

        // Draw sex love icon and count at the bottom of the date cell
        if (sexCount > 0) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = context.getColor(R.color.primary)
                textSize = 30f
                try {
                    typeface = resources.getFont(R.font.li_ador_noirrit_regular)
                } catch (e: Exception) {}
            }
            // Draw text representing love heart or multiple love hearts
            // ❤️ = love, ❤️❤️ = 2 loves, ❤️❤️ +১ = 3 loves, ❤️❤️ +∞ = >=4 loves
            val sexText = when {
                sexCount == 1 -> "❤️"
                sexCount == 2 -> "❤️❤️"
                sexCount == 3 -> "❤️❤️ +১"
                else -> "❤️❤️ +∞"
            }
            val textWidth = textPaint.measureText(sexText)
            canvas.drawText(sexText, (w - textWidth) / 2f, h * 0.88f, textPaint)
        }
    }
}
