package io.github.michelelopsdev.zeroagent

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CipherDiskTest {
    @Test
    fun `le linee collegano ogni punto una volta, senza incroci e con giri corti`() {
        val borders = (0..7).flatMap { a -> (a + 1..7).flatMap { b -> (b + 1..7).map { c -> listOf(a, b, c) } } }
        assertEquals(56, borders.size)
        for (from in borders) for (to in borders) {
            val lines = connect(from, to, positions = 8)
            assertEquals(to.toSet(), lines.map { it.second.mod(8) }.toSet())
            assertTrue(lines.zipWithNext().all { (one, next) -> one.second < next.second })
            assertTrue(lines.last().second < lines.first().second + 8)
            assertTrue(lines.all { (start, end) -> abs(end - start) <= 5 }, "$from $to $lines")
        }
    }
}
