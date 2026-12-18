package app.leyline

import app.leyline.data.Quarter
import app.leyline.data.State
import app.leyline.data.Trip
import app.leyline.data.json
import app.leyline.data.stateOf
import app.leyline.domain.Kind
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

/** The backup file is the state's own JSON (#23): what goes out must come back the same. */
@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
class BackupTest {
    @Test
    fun aCopyComesBackWhole() {
        val q = Quarter("1", "Сады", "Gardens", 55.75, 37.60, Kind.GARDEN, Kind.HOMES, visits = 5, firstDay = 1)
        val s = State(
            onboarded = true, homeLat = 55.75, homeLon = 37.6, quarters = mapOf("1" to q), power = 42,
            bag = mapOf("moss" to 3), known = setOf("r1"), stock = mapOf("r1" to 2),
            trips = listOf(Trip(start = 1000, end = 5000, meters = 1234.5, quarters = listOf("1"))), spirits = mapOf("fox" to 2), nextId = 7,
        )
        val back = stateOf(JSONObject(s.json().put("leylineBackup", 1).toString()))
        assertEquals(s.copy(trips = emptyList()), back.copy(trips = emptyList()))
        assertEquals(s.trips.map { it.start to it.meters }, back.trips.map { it.start to it.meters })
    }

    @Test
    fun loadingACopyReplacesTheGameButKeepsThisPhonesCar() = kotlinx.coroutines.runBlocking {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val game = app.leyline.data.Game(ctx, kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined))
        game.edit { it.copy(onboarded = true, power = 99, btAddr = "AA", btName = "Old car") }
        val file = game.backup()
        game.edit { it.copy(power = 1, btAddr = "BB", btName = "New car") }
        val b = game.readBackup(file)!!
        org.junit.Assert.assertTrue(game.restore(b))
        assertEquals(99, game.now.power)
        assertEquals("BB", game.now.btAddr)
        // a stranger's JSON isn't taken for a copy
        org.junit.Assert.assertNull(game.readBackup("{\"power\": 5}"))
        org.junit.Assert.assertNull(game.readBackup("not json"))
    }
}
