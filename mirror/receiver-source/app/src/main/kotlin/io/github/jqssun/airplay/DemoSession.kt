package io.github.jqssun.airplay

/** Monotonic, session-scoped demo budget; reconnecting begins a new demo. */
class DemoSession(private val unlimited: Boolean) {
    enum class Event { NONE, WARNING, EXPIRED }
    private var startedAt: Long? = null
    private var warned = false
    fun tick(active: Boolean, now: Long): Event {
        if (!active || unlimited) { startedAt = null; warned = false; return Event.NONE }
        val start = startedAt ?: now.also { startedAt = it }
        val elapsed = now - start
        if (elapsed >= 300_000L) return Event.EXPIRED
        if (elapsed >= 240_000L && !warned) { warned = true; return Event.WARNING }
        return Event.NONE
    }
}
