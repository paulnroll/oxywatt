package com.oxywatt.core.power

import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Test

class TrainingResponseTest {
    @Test
    fun `constant paired effort yields the known heart rate and workload`() {
        val response = TrainingResponse()
        repeat(300) { response.accept(0, it.toLong(), 150.0, 142.0) }
        assertEquals(TrainingResponseResult(142.0, 150.0), response.result)
    }

    @Test
    fun `pause gap and absent heart rate prevent a qualifying block`() {
        val pause = TrainingResponse()
        val gap = TrainingResponse()
        val absent = TrainingResponse()
        repeat(300) {
            pause.accept(if (it < 150) 0 else 1, it.toLong(), 150.0, 140.0)
            gap.accept(0, it.toLong() + if (it < 150) 0 else 6, 150.0, 140.0)
            absent.accept(0, it.toLong(), 150.0, if (it % 4 == 0) null else 140.0)
        }
        for (response in listOf(pause, gap, absent)) {
            assertNull(response.result)
            assertEquals(TrainingResponseReason.COVERAGE, response.reason)
        }
    }

    @Test
    fun `unstable power and activity limit produce distinct refusals`() {
        val response = TrainingResponse()
        repeat(300) {
            response.accept(0, it.toLong(), if (it % 2 == 0) 100.0 else 200.0, 140.0)
        }
        assertNull(response.result)
        assertEquals(TrainingResponseReason.STABILITY, response.reason)
        response.accept(0, 21600, 150.0, 140.0)
        assertEquals(TrainingResponseReason.LIMIT, response.reason)
    }
}
