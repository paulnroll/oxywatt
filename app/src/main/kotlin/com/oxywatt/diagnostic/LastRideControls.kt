package com.oxywatt.diagnostic

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.oxywatt.diagnostic.persistence.AnalysisStatus

internal class LastRideControls(
    context: Context,
    calculate: (LastRideTarget) -> Unit,
) : LinearLayout(context) {
    private var displayed = LastRideSnapshot()
    private val summary = TextView(context).apply { textSize = 17f }
    private val calculateButton =
        Button(context).apply {
            setText(R.string.last_ride_calculate)
            setOnClickListener {
                if (displayed.curve.canCalculate) displayed.target?.let(calculate)
            }
        }
    private val openButton =
        Button(context).apply {
            setText(R.string.last_ride_open)
            setOnClickListener {
                val curve = displayed.curve
                if (curve.saved?.status == AnalysisStatus.AVAILABLE) {
                    AlertDialog.Builder(context)
                        .setTitle(R.string.last_ride_open)
                        .setMessage(liveCurveText(context, curve))
                        .setPositiveButton(android.R.string.ok, null)
                        .show()
                }
            }
        }

    init {
        orientation = VERTICAL
        addView(
            TextView(context).apply {
                textSize = 21f
                setText(R.string.last_ride_title)
            }
        )
        addView(summary)
        addView(calculateButton)
        addView(openButton)
        render(displayed)
    }

    fun render(state: LastRideSnapshot) {
        displayed = state
        val curve = state.curve
        val saved = curve.saved?.takeIf { it.status == AnalysisStatus.AVAILABLE }
        summary.text =
            buildList {
                    val session = curve.session
                    if (session == null) add(context.getString(state.emptyText))
                    else {
                        add(
                            context.getString(
                                R.string.last_ride_end,
                                session.lastReceipt.utc.toString(),
                            )
                        )
                        add(sessionText(context, session))
                        add(
                            when {
                                curve.reason == LiveCurveReason.INSUFFICIENT_COVERAGE ->
                                    context.getString(R.string.last_ride_insufficient_coverage)
                                curve.status == LiveCurveStatus.READY ->
                                    context.getString(R.string.last_ride_ready)
                                else -> liveCurveText(context, curve, includeDetails = false)
                            }
                        )
                        if (
                            saved?.terminal?.curve?.snapshot?.durations?.none {
                                it.record != null
                            } == true
                        )
                            add(context.getString(R.string.live_curve_no_window))
                    }
                    state.notice
                        ?.takeIf { it != curve.reason }
                        ?.let {
                            add(context.getString(liveCurveReasonResource(it)))
                        }
                }
                .joinToString("\n")
        calculateButton.visibility = if (curve.canCalculate) View.VISIBLE else View.GONE
        calculateButton.setText(
            if (curve.status in setOf(LiveCurveStatus.PENDING, LiveCurveStatus.FAILED))
                R.string.last_ride_retry
            else R.string.last_ride_calculate
        )
        openButton.visibility = if (saved != null) View.VISIBLE else View.GONE
    }
}
