package app.leyline

import app.leyline.data.Idle
import app.leyline.data.State
import app.leyline.data.Trip
import app.leyline.data.json
import app.leyline.data.stateOf
import app.leyline.domain.Book
import app.leyline.domain.Clues
import app.leyline.domain.Lab
import app.leyline.domain.Ranks
import app.leyline.domain.Weekly
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
class PathTest {
    private val min = 60_000L
    private val t0 = 1_000_000_000L

    /** #12: copper + resin is one short of the generous road: the page shows both, and still hides the third. */
    @Test fun aWarmDudShowsOnItsPage() {
        val near = Clues.fromTrials(setOf(Lab.key(listOf("copper", "resin"))), emptySet())
        assertEquals(setOf("harvest:copper", "harvest:resin"), near)
        // once the page is found, the dud tells nothing more
        assertTrue(Clues.fromTrials(setOf(Lab.key(listOf("copper", "resin"))), setOf("harvest")).isEmpty())
        // a cold set tells nothing
        assertTrue(Clues.fromTrials(setOf(Lab.key(listOf("lily", "copper"))), emptySet()).isEmpty())
    }

    @Test fun everyRecipeIsItsOwnSet() {
        val sets = Book.recipes.map { it.needs.keys }
        assertEquals(sets.size, sets.toSet().size)
    }

    /** #11: a pause keeps the ride for hours, then lets it go. */
    @Test fun aPauseWaits() {
        assertFalse(Idle.over(t0 + 90 * min, t0 - 30 * min, t0, 0, t0 + 90 * min, metro = false, pausedAt = t0))
        assertTrue(Idle.over(t0 + 181 * min, t0 - 30 * min, t0, 0, t0 + 181 * min, metro = false, pausedAt = t0))
    }

    @Test fun theWarningComesBeforeTheEnd() {
        val left = Idle.left(t0 + 16 * min, t0 - 30 * min, t0, 0, t0 + 16 * min, metro = false)
        assertTrue(left in 0..Idle.WARN)
    }

    @Test fun threeDifferentTrialsAWeek() {
        for (w in 20_000L..20_100L step 7) {
            val ts = Weekly.tasks(w)
            assertEquals(3, ts.map { it.id }.toSet().size)
            assertEquals(ts.map { it.id }, Weekly.tasks(w).map { it.id })
        }
    }

    @Test fun ridesOfTheWeekCount() {
        val week = app.leyline.domain.weekStart(app.leyline.domain.today())
        val start = java.time.LocalDate.ofEpochDay(week).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() + 3600_000L
        val s = State(week = week, trips = listOf(Trip(start, meters = 20_000.0), Trip(start + 1000, meters = 12_000.0, night = true)))
        assertEquals(32, Weekly.byId.getValue("km").measure(s, Weekly.rides(s)))
        assertEquals(1, Weekly.byId.getValue("night").measure(s, Weekly.rides(s)))
        assertEquals(1, Weekly.byId.getValue("long").measure(s, Weekly.rides(s)))
    }

    @Test fun ranksClimbAndPay() {
        val s = State(known = Book.recipes.take(10).map { it.id }.toSet())
        assertEquals(200, Ranks.score(s))
        val g = Ranks.grant(s)
        assertEquals(1, g.rank)
        assertEquals(Ranks.reward(1), g.power)
        // granted once only
        assertEquals(g, Ranks.grant(g))
    }

    @Test fun theNewFieldsAreKept() {
        val s = State(rank = 3, week = 20_000, weekBrews = 2, weekTrials = 1, weekDone = setOf("km", "chest"),
            trip = Trip(t0, pausedAt = t0 + 5, pausedMs = 77))
        val back = stateOf(org.json.JSONObject(s.json().toString()))
        assertEquals(3, back.rank); assertEquals(20_000L, back.week); assertEquals(2, back.weekBrews); assertEquals(1, back.weekTrials)
        assertEquals(setOf("km", "chest"), back.weekDone)
        assertEquals(t0 + 5, back.trip?.pausedAt); assertEquals(77L, back.trip?.pausedMs)
    }
}
