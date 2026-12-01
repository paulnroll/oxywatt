package com.oxywatt.diagnostic

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import com.oxywatt.diagnostic.persistence.AnalysisStatus
import java.time.ZoneOffset
import kotlin.math.max
import org.json.JSONObject

internal class TrainingResponseControls(context: Context) : LinearLayout(context) {
    private val preferences =
        context.getSharedPreferences("training-response-v1", Context.MODE_PRIVATE)
    private val group =
        EditText(context).apply {
            setSingleLine()
            setHint(R.string.training_response_group)
            setText(preferences.getString("group", ""))
        }
    private val indoor = CheckBox(context).apply { setText(R.string.training_response_indoor) }
    private val workouts = Spinner(context)
    private val calculate = Button(context).apply { setText(R.string.training_response_calculate) }
    private val summary = TextView(context)
    private val chart = TrainingResponseChart(context)
    private var state: TrainingResponseSnapshot? = null
    private var loadedGroup = false

    init {
        orientation = VERTICAL
        addView(
            TextView(context).apply {
                textSize = 21f
                setText(R.string.training_response_title)
            }
        )
        addView(group)
        addView(
            Button(context).apply {
                setText(R.string.training_response_history)
                setOnClickListener { request(false) }
            }
        )
        addView(workouts)
        addView(indoor)
        addView(calculate)
        addView(summary)
        addView(
            chart,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                (144 * resources.displayMetrics.density).toInt(),
            ),
        )
        calculate.setOnClickListener { request(true) }
        workouts.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long,
                ) {
                    state?.let(::renderSummary)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
    }

    private fun request(calculate: Boolean) {
        val name = group.text.toString().trim().take(64)
        if (name.isEmpty() || (calculate && !indoor.isChecked)) {
            summary.setText(R.string.training_response_confirm)
            return
        }
        val session =
            if (calculate)
                state?.rows?.getOrNull(workouts.selectedItemPosition)?.session?.id ?: return
            else null
        preferences.edit().putString("group", name).apply()
        DiagnosticRuntime.requestTrainingResponse(name, session)
    }

    fun render(next: TrainingResponseSnapshot) {
        if (
            !loadedGroup &&
                next.group.isEmpty() &&
                next != TrainingResponseSnapshot() &&
                group.text.isNotBlank()
        ) {
            loadedGroup = true
            DiagnosticRuntime.requestTrainingResponse(group.text.toString(), null)
        }
        if (state == next) return
        val selected = state?.rows?.getOrNull(workouts.selectedItemPosition)?.session?.id
        if (state?.rows?.map { it.session.id } != next.rows.map { it.session.id }) {
            val labels =
                next.rows.map { row ->
                    row.session.firstReceipt.utc
                        .atOffset(ZoneOffset.UTC)
                        .toLocalDateTime()
                        .toString()
                }
            workouts.adapter =
                ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, labels)
            val index = next.rows.indexOfFirst { it.session.id == selected }
            if (next.rows.isNotEmpty())
                workouts.setSelection(if (index >= 0) index else labels.lastIndex)
        }
        state = next
        calculate.isEnabled = !next.busy && next.rows.isNotEmpty()
        renderSummary(next)
        chart.update(next.rows)
    }

    private fun renderSummary(next: TrainingResponseSnapshot) {
        val row = next.rows.getOrNull(workouts.selectedItemPosition)
        val latest = row?.saved
        val terminal = latest?.terminal
        summary.text =
            when {
                next.busy -> context.getString(R.string.training_response_working)
                next.failed -> context.getString(R.string.training_response_failed)
                latest?.status == AnalysisStatus.PENDING ->
                    context.getString(R.string.training_response_pending)
                terminal?.status == AnalysisStatus.AVAILABLE ->
                    context.getString(
                        R.string.training_response_value,
                        terminal.value!!,
                        JSONObject(terminal.quality!!).getDouble("watts"),
                        row.session.firstReceipt.utc
                            .atOffset(ZoneOffset.UTC)
                            .toLocalDate()
                            .toString(),
                        next.group,
                    )
                terminal != null ->
                    context.getString(
                        when (terminal.reason) {
                            "COVERAGE" -> R.string.training_response_coverage
                            "STABILITY" -> R.string.training_response_stability
                            "LIMIT" -> R.string.training_response_limit
                            else -> R.string.training_response_failed
                        }
                    )
                else -> context.getString(R.string.training_response_empty)
            }
    }
}

internal class TrainingResponseChart(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val foreground = TextView(context).currentTextColor
    private var rows = emptyList<TrainingResponseRow>()

    fun update(value: List<TrainingResponseRow>) {
        rows = value
        val count = rows.count { it.saved?.terminal?.value != null }
        contentDescription = context.getString(R.string.training_response_chart, count)
        visibility = if (count > 0) VISIBLE else GONE
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val values = rows.mapNotNull { it.saved?.terminal?.value }
        if (values.isEmpty()) return
        val density = resources.displayMetrics.density
        val left = 44 * density
        val right = width - 18 * density
        val top = 14 * density
        val bottom = height - 23 * density
        if (right <= left || bottom <= top) return
        val min = values.min() - 3
        val max = values.max() + 3
        val start = rows.first().session.firstReceipt.utc
        val end = rows.last().session.firstReceipt.utc
        val span = max(1L, end.epochSecond - start.epochSecond)
        paint.textSize = 11 * density
        paint.strokeWidth = density
        paint.style = Paint.Style.FILL
        for (index in 0..2) {
            val y = top + (bottom - top) * index / 2
            paint.color = foreground
            paint.alpha = 185
            canvas.drawText(
                (max - (max - min) * index / 2).toInt().toString(),
                4 * density,
                y + 4 * density,
                paint,
            )
            paint.alpha = 55
            canvas.drawLine(left, y, right, y, paint)
        }
        paint.alpha = 255
        val firstLabel = start.atOffset(ZoneOffset.UTC).toLocalDate().toString()
        val lastLabel = end.atOffset(ZoneOffset.UTC).toLocalDate().toString()
        canvas.drawText(firstLabel, left, height - 4 * density, paint)
        if (firstLabel != lastLabel) {
            canvas.drawText(
                lastLabel,
                right - paint.measureText(lastLabel),
                height - 4 * density,
                paint,
            )
        }
        val path = Path()
        val points = mutableListOf<Pair<Float, Float>>()
        var connected = false
        for (row in rows) {
            val value = row.saved?.terminal?.value
            if (value == null) {
                connected = false
                continue
            }
            val x =
                left +
                    (right - left) *
                        ((row.session.firstReceipt.utc.epochSecond - start.epochSecond).toFloat() /
                            span)
            val y = bottom - (bottom - top) * ((value - min) / (max - min)).toFloat()
            if (connected) path.lineTo(x, y) else path.moveTo(x, y)
            points += x to y
            connected = true
        }
        paint.color = 0xff42a5a0.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f * density
        canvas.drawPath(path, paint)
        paint.style = Paint.Style.FILL
        val valuesByRow = rows.map { it.saved?.terminal?.value }
        var pointIndex = 0
        for (index in valuesByRow.indices) {
            if (valuesByRow[index] == null) continue
            val (x, y) = points[pointIndex++]
            if (
                valuesByRow.getOrNull(index - 1) == null && valuesByRow.getOrNull(index + 1) == null
            ) {
                canvas.drawCircle(x, y, 2 * density, paint)
            }
        }
        val (x, y) = points.last()
        canvas.drawCircle(x, y, 4 * density, paint)
    }
}
