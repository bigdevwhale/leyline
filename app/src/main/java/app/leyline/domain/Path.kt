package app.leyline.domain

import app.leyline.data.State
import app.leyline.data.Trip

/**
 * The wizard's ranks: how far you've come, read from everything the game already keeps – kilometres of the
 * beasts, recipes found, spirit friends, awakenings, residents helped, quarters and the tower. Nothing is ever
 * taken away, so a rank once reached stays. Each rank adds 3% to the power of a ride and gives some power and
 * a clue to a recipe at once.
 */
object Ranks {
    class Rank(val ru: String, val en: String, val from: Int) { val name get() = tr(ru, en) }

    val all = listOf(
        Rank("Подмастерье", "Apprentice", 0),
        Rank("Ученик чародея", "Wizard's pupil", 100),
        Rank("Травник", "Herbalist", 250),
        Rank("Ведун", "Wise one", 500),
        Rank("Заклинатель", "Spellcaster", 900),
        Rank("Чародей", "Sorcerer", 1500),
        Rank("Магистр троп", "Master of paths", 2400),
        Rank("Архимаг", "Archmage", 3600),
        Rank("Владыка жил", "Lord of the lines", 5200),
        Rank("Легенда города", "Legend of the city", 7500),
    )

    /** Each rank: +3% to the power of a ride. */
    fun bonus(rank: Int) = 1.0 + 0.03 * rank

    /** Power given on reaching rank [r]. */
    fun reward(r: Int) = 50 * r

    /** Where mastery comes from, as (what, points) – shown on the page, so it's never a mystery. */
    fun parts(s: State): List<Pair<String, Int>> = listOf(
        tr("километры зверей", "the beasts' kilometres") to s.mounts.values.sumOf { it.km }.toInt(),
        tr("рецепты × 20", "recipes × 20") to 20 * s.known.size,
        tr("пробуждения × 40", "awakenings × 40") to 40 * s.mounts.values.sumOf { it.stage },
        tr("друзья-духи × 30", "spirit friends × 30") to 30 * s.friends().size,
        tr("просьбы жителей × 25", "residents' requests × 25") to 25 * s.folk.sumOf { it.step },
        tr("кварталы × 5", "quarters × 5") to 5 * s.quarters.values.count { it.visits > 0 },
        tr("уют башни × 15", "tower comforts × 15") to 15 * s.decor.size,
        tr("святилища × 10", "sanctums × 10") to 10 * s.sanctums.count { it.awake },
    )

    fun score(s: State) = parts(s).sumOf { it.second }

    fun level(score: Int) = all.indexOfLast { score >= it.from }.coerceAtLeast(0)

    /** Progress to the next rank, 0..1, and the points it still needs (0 at the top). */
    fun next(s: State): Pair<Float, Int> {
        val sc = score(s); val l = level(sc)
        if (l >= all.size - 1) return 1f to 0
        val a = all[l].from; val b = all[l + 1].from
        return ((sc - a).toFloat() / (b - a)).coerceIn(0f, 1f) to (b - sc)
    }

    /** Grants ranks newly reached: their power, a clue each, and one message for them all. */
    fun grant(s0: State, say: (String) -> Unit = {}): State {
        val l = level(score(s0))
        if (l <= s0.rank) return s0
        var s = s0
        var p = 0
        for (r in s0.rank + 1..l) { p += reward(r); s = Clues.give(s) {} }
        s = s.copy(rank = l, power = s.power + p)
        say(tr("Новое звание: ${all[l].ru}! +$p силы, сила поездок +${3 * l}%", "A new rank: ${all[l].en}! +$p power, rides give +${3 * l}% power"))
        return s
    }
}

/**
 * Trials of the week: three small goals, the same for the whole week, picked anew each Monday. Each done gives
 * power and a handful of one ingredient; all three open the chest of the week (power, star shards and a clue).
 * A missed week takes nothing away – the next simply brings new ones.
 */
object Weekly {
    class Task(val id: String, val ru: String, val en: String, val goal: Int, val measure: (State, List<Trip>) -> Int) {
        val name get() = tr(ru, en)
    }

    val pool = listOf(
        Task("km", "Проехать 30 км", "Ride 30 km", 30) { _, w -> w.sumOf { it.km }.toInt() },
        Task("rides", "Совершить 6 поездок", "Make 6 rides", 6) { _, w -> w.size },
        Task("night", "3 поездки после заката", "3 rides after sunset", 3) { _, w -> w.count { it.night } },
        Task("dawn", "2 поездки на рассвете или закате", "2 rides at sunrise or sunset", 2) { _, w -> w.count { it.twilight } },
        Task("fresh", "Открыть 2 новых квартала", "Discover 2 new quarters", 2) { _, w -> w.sumOf { it.fresh.size } },
        Task("cells", "Проехать 50 новых мест карты", "Ride through 50 new places of the map", 50) { _, w -> w.sumOf { it.newCells } },
        Task("long", "Одна поездка от 15 км", "One ride of 15 km or more", 1) { _, w -> w.count { it.km >= 15 } },
        Task("kinds", "Побывать в кварталах 4 разных видов", "Visit quarters of 4 different kinds", 4) { s, w -> w.flatMap { it.quarters }.mapNotNull { s.quarters[it]?.kind }.toSet().size },
        Task("beasts", "Прокатиться на двух разных зверях", "Ride two different beasts", 2) { _, w -> w.map { it.beast }.toSet().size },
        Task("brew", "Сварить 2 зелья", "Brew 2 potions", 2) { s, _ -> s.weekBrews },
        Task("trial", "Провести 3 опыта в котле", "Make 3 experiments in the cauldron", 3) { s, _ -> s.weekTrials },
        Task("ingr", "Собрать 8 разных ингредиентов", "Gather 8 different ingredients", 8) { _, w -> w.flatMap { it.gains.keys }.toSet().size },
        Task("weekend", "Поездка в выходные", "A ride at the weekend", 1) { _, w -> w.count { java.time.LocalDate.ofEpochDay(dayOf(it.start)).dayOfWeek.value >= 6 } },
        Task("shard", "Найти 3 звёздных осколка", "Find 3 star shards", 3) { _, w -> w.sumOf { it.gains["shard"] ?: 0 } },
    )
    val byId = pool.associateBy { it.id }

    const val POWER = 60
    const val GOODS = 2
    const val CHEST_POWER = 150
    const val CHEST_SHARDS = 2
    const val CHEST = "chest"

    private val GIFTS = listOf("wind", "stone", "mist", "resin", "moon", "dawn", "wax", "dust", "ink", "spark", "feather", "lily", "copper", "shard")

    /** The week's three, the same all week long. */
    fun tasks(week: Long): List<Task> {
        val r = Rand(hash("week:$week"))
        val left = pool.toMutableList()
        return List(3) { left.removeAt(r.int(left.size)) }
    }

    /** The ingredient a task gives this week. */
    fun gift(week: Long, id: String) = GIFTS[Rand(hash("weekgift:$week:$id")).int(GIFTS.size)]

    /** The week's rides. */
    fun rides(s: State) = s.trips.filter { weekStart(dayOf(it.start)) == s.week }

    fun progress(s: State, t: Task) = t.measure(s, rides(s)).coerceAtMost(t.goal)
    fun done(s: State, t: Task) = progress(s, t) >= t.goal
    fun claimable(s: State, t: Task) = done(s, t) && t.id !in s.weekDone
    fun chestReady(s: State) = CHEST !in s.weekDone && tasks(s.week).all { it.id in s.weekDone }

    /** Something waits to be taken: the round button glows. */
    fun waiting(s: State) = tasks(s.week).any { claimable(s, it) } || chestReady(s)

    /** A new week clears the counters and brings new trials. */
    fun roll(s: State, say: (String) -> Unit = {}): State {
        val wk = weekStart(today())
        if (s.week == wk) return s
        if (s.week != 0L) say(tr("Новая неделя – новые испытания в башне", "A new week – new trials in the tower"))
        return s.copy(week = wk, weekBrews = 0, weekTrials = 0, weekDone = emptySet())
    }
}
