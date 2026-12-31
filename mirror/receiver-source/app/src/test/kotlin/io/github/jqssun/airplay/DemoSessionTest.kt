package io.github.jqssun.airplay
import org.junit.Assert.assertEquals
import org.junit.Test
class DemoSessionTest {
    @Test fun demoWarnsOnceAndExpiresAtFiveMinutes() {
        val s = DemoSession(false)
        assertEquals(DemoSession.Event.NONE, s.tick(true, 5000))
        assertEquals(DemoSession.Event.NONE, s.tick(true, 244999))
        assertEquals(DemoSession.Event.WARNING, s.tick(true, 245000))
        assertEquals(DemoSession.Event.NONE, s.tick(true, 250000))
        assertEquals(DemoSession.Event.NONE, s.tick(true, 304999))
        assertEquals(DemoSession.Event.EXPIRED, s.tick(true, 305000))
    }
    @Test fun idleAndReconnectResetBudget() {
        val s = DemoSession(false)
        s.tick(true, 0); s.tick(false, 500000)
        assertEquals(DemoSession.Event.NONE, s.tick(true, 700000))
        assertEquals(DemoSession.Event.EXPIRED, s.tick(true, 1000000))
    }
    @Test fun unlimitedNeverExpires() {
        val s = DemoSession(true)
        s.tick(true, 0)
        assertEquals(DemoSession.Event.NONE, s.tick(true, 99999999))
    }
}
