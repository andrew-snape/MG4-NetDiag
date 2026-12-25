package com.mg4.netdiag

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.util.concurrent.Callable
import java.util.concurrent.Executors

class JournalTest {

    /** Probes log from many threads at once: every timestamp must come out right. */
    @Test
    fun timestampsAreRightFromManyThreads() {
        val pool = Executors.newFixedThreadPool(8)
        try {
            val base = LocalDateTime.of(2026, 12, 25, 9, 0, 0)
            val jobs = (0 until 8).map { t ->
                pool.submit(Callable {
                    (0 until 2000).count { i ->
                        val at = base.plusSeconds((t * 2000 + i).toLong())
                        Journal.timestamp(at) != "%s %s.000".format(at.toLocalDate(), at.toLocalTime().toString().let { if (it.length == 5) "$it:00" else it })
                    }
                })
            }
            assertEquals(0, jobs.sumOf { it.get() })
        } finally {
            pool.shutdownNow()
        }
    }
}
