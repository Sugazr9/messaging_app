package com.example.massmessagingapp.views

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.graphics.withTranslation
import com.example.massmessagingapp.R

class ComicTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.textViewStyle
) : AppCompatTextView(context, attrs, defStyleAttr) {

    var offset = 1.5f
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        val offsetPx = offset * resources.displayMetrics.density
        val textLayout = layout ?: return
        val originalColor = paint.color

        canvas.withTranslation(
            compoundPaddingLeft.toFloat(),
            totalPaddingTop.toFloat()
        ) {
            // Magenta layer
            withTranslation(offsetPx, -offsetPx) {
                paint.color = context.getColor(R.color.colorAccentSecondary)
                textLayout.draw(this)
            }

            // Turquoise layer
            withTranslation(-offsetPx, offsetPx) {
                paint.color = context.getColor(R.color.colorAccent)
                textLayout.draw(this)
            }

            // Main text
            paint.color = currentTextColor
            textLayout.draw(this)
        }

        paint.color = originalColor
    }
}