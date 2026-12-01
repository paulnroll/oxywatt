package com.oxywatt.diagnostic

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.oxywatt.diagnostic.persistence.*
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [32, 34])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class TrainingResponseControllerTest {
    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun `chart draws continuous line and leaves a gap for unavailable workouts`() {
        val name = "response-chart-${UUID.randomUUID()}.db"
        val id = FitHistoryImporter(context, name).importArchive(fitArchiveFixture(context))
        val session = InputRepository(context, name).use { it.session(id)!! }
        val chart = TrainingResponseChart(context)
        val width = 400
        val height = 150
        chart.layout(0, 0, width, height)
        fun row(day: Long, bpm: Double?): TrainingResponseRow {
            val at = session.firstReceipt.utc.plusSeconds(day * 86_400)
            val workout =
                session.copy(
                    id = UUID(0, day + 1),
                    firstReceipt = session.firstReceipt.copy(utc = at),
                )
            val terminal =
                if (bpm == null) {
                    AnalysisTerminal(
                        AnalysisStatus.UNAVAILABLE,
                        at,
                        reason = "COVERAGE",
                    )
                } else {
                    AnalysisTerminal(
                        AnalysisStatus.AVAILABLE,
                        at,
                        bpm,
                        "bpm",
                        "experimental",
                    )
                }
            val slot = AnalysisSlot(workout.id, "response", "trainer")
            return TrainingResponseRow(
                workout,
                StoredAnalysis(day + 1, slot, "test", terminal),
            )
        }
        fun tealPixelsNearCenter(): Int {
            val bitmap =
                android.graphics.Bitmap.createBitmap(
                    width,
                    height,
                    android.graphics.Bitmap.Config.ARGB_8888,
                )
            chart.draw(android.graphics.Canvas(bitmap))
            return (width / 3..(width * 2 / 3)).sumOf { x ->
                (0 until height).count { y -> bitmap.getPixel(x, y) == 0xff42a5a0.toInt() }
            }
        }
        chart.update(emptyList())
        assertEquals(android.view.View.GONE, chart.visibility)
        chart.update(listOf(row(0, 140.0)))
        assertEquals(android.view.View.VISIBLE, chart.visibility)
        chart.update(listOf(row(0, 140.0), row(1, 140.0), row(2, 140.0)))
        assertTrue(tealPixelsNearCenter() > 0)
        chart.update(listOf(row(0, 140.0), row(1, null), row(2, 140.0)))
        assertEquals(0, tealPixelsNearCenter())
        context.deleteDatabase(name)
    }

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `FIT result yields to recording and reopens in the exact cohort and generation`() {
        val name = "response-${UUID.randomUUID()}.db"
        val id =
            FitHistoryImporter(context, name)
                .importArchive(fitArchiveFixture(context, power = 150.0, seconds = 320))
        var allowed = false
        var generation = 0L
        InputRepository(context, name).use { inputs ->
            AnalysisRepository(context, name).use { analyses ->
                val controller = TrainingResponseController(inputs, analyses) { allowed }
                controller.request("Trainer A", id)
                repeat(6) { controller.pump() }
                assertTrue(controller.snapshot().rows.isEmpty())
                allowed = true
                repeat(12) { if (controller.hasWork) controller.pump() }
                val result = controller.snapshot().rows.single().saved!!
                assertEquals(id, result.slot.session)
                assertEquals(120.0, result.terminal!!.value!!, 0.0)
                generation = result.generation
                controller.request("Trainer B", null)
                controller.pump()
                assertNull(controller.snapshot().rows.single().saved)
            }
        }
        InputRepository(context, name).use { inputs ->
            AnalysisRepository(context, name).use { analyses ->
                val controller = TrainingResponseController(inputs, analyses) { true }
                controller.request("Trainer A", null)
                controller.pump()
                assertEquals(generation, controller.snapshot().rows.single().saved!!.generation)
                controller.request("Trainer A", id)
                repeat(12) { if (controller.hasWork) controller.pump() }
                assertTrue(controller.snapshot().rows.single().saved!!.generation > generation)
            }
        }
        context.deleteDatabase(name)
    }

    @Test
    fun `short FIT saves unavailable without a numeric result`() {
        val name = "response-${UUID.randomUUID()}.db"
        val id =
            FitHistoryImporter(context, name)
                .importArchive(fitArchiveFixture(context, power = 150.0))
        InputRepository(context, name).use { inputs ->
            AnalysisRepository(context, name).use { analyses ->
                val controller = TrainingResponseController(inputs, analyses) { true }
                controller.request("Trainer A", id)
                repeat(5) { if (controller.hasWork) controller.pump() }
                val result = controller.snapshot().rows.single().saved!!
                assertEquals(AnalysisStatus.UNAVAILABLE, result.status)
                assertEquals("COVERAGE", result.terminal!!.reason)
                assertNull(result.terminal.value)
            }
        }
        context.deleteDatabase(name)
    }
}
