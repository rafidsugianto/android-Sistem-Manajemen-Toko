package com.vintagecafe.inventaris.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.vintagecafe.inventaris.R
import kotlin.math.max

data class DayBar(val label: String, val masuk: Int, val keluar: Int)

class BarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var data: List<DayBar> = emptyList()

    private val pMasuk = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.emerald_jade)
    }
    private val pKeluar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.emerald_mint)
    }
    private val pGrid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.line)
        strokeWidth = 2f
    }
    private val pLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.emerald_forest)
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }
    private val rect = RectF()

    fun setData(list: List<DayBar>) {
        data = list
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty()) return

        val pt = 20f
        val pb = 42f
        val px = 16f
        val chartH = height - pt - pb
        val chartW = width - px * 2
        if (chartH <= 0f || chartW <= 0f) return

        val maxVal = max(4, data.maxOf { max(it.masuk, it.keluar) })
        canvas.drawLine(px, pt + chartH, width - px, pt + chartH, pGrid)
        canvas.drawLine(px, pt + chartH / 2f, width - px, pt + chartH / 2f, pGrid)

        val colW = chartW / data.size
        val barW = (colW * 0.28f).coerceAtMost(28f)
        val gap = 6f

        data.forEachIndexed { idx, d ->
            val cx = px + colW * idx + colW / 2f

            val hM = (d.masuk.toFloat() / maxVal) * chartH
            rect.set(cx - barW - gap / 2f, pt + chartH - hM, cx - gap / 2f, pt + chartH)
            canvas.drawRoundRect(rect, 8f, 8f, pMasuk)

            val hK = (d.keluar.toFloat() / maxVal) * chartH
            rect.set(cx + gap / 2f, pt + chartH - hK, cx + gap / 2f + barW, pt + chartH)
            canvas.drawRoundRect(rect, 8f, 8f, pKeluar)

            canvas.drawText(d.label, cx, height - 10f, pLabel)
        }
    }
}
