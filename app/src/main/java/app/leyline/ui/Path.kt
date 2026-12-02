package app.leyline.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.leyline.data.State
import app.leyline.domain.Book
import app.leyline.domain.Ranks
import app.leyline.domain.Weekly
import app.leyline.domain.fmt
import app.leyline.domain.fmtDayShort
import app.leyline.domain.tr

/** The wizard's path: the rank and what it's made of, and the trials of this week. */
@Composable
fun PathSheet(s0: State, onDismiss: () -> Unit) {
    val g = LocalGame
    // the counters of a week gone by are shown as the new week's, even before anything is saved
    val s = Weekly.roll(s0)
    Sheet(onDismiss) {
        val rank = Ranks.all[s.rank.coerceIn(0, Ranks.all.size - 1)]
        Title(tr("Путь чародея", "The wizard's path"), tr("Звание: ${rank.ru}", "Rank: ${rank.en}"))
        Spacer(Modifier.height(8.dp))
        val (v, left) = Ranks.next(s)
        Meter(v)
        Text(if (left > 0) tr("До звания «${Ranks.all[s.rank + 1].ru}»: ${fmt(left)} очков мастерства", "To «${Ranks.all[s.rank + 1].en}»: ${fmt(left)} points of mastery")
            else tr("Выше званий нет. Город знает ваше имя.", "There's no higher rank. The city knows your name."), style = T.small, modifier = Modifier.padding(top = 4.dp))
        Text(tr("Каждое звание – +3% к силе поездок, немного силы и подсказка к рецепту. Сейчас: +${3 * s.rank}%.",
            "Every rank gives +3% to the power of rides, some power and a clue to a recipe. Now: +${3 * s.rank}%."), style = T.tiny, modifier = Modifier.padding(top = 2.dp))
        Spacer(Modifier.height(6.dp))
        Text(tr("Мастерство: ${fmt(Ranks.score(s))}", "Mastery: ${fmt(Ranks.score(s))}"), style = T.h3)
        Ranks.parts(s).filter { it.second > 0 }.forEach { (what, n) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 1.dp)) {
                Text(what.replaceFirstChar { it.uppercase() }, style = T.small, modifier = Modifier.weight(1f))
                Text(fmt(n), style = T.smallB)
            }
        }

        Ornament()
        Title(tr("Испытания недели", "Trials of the week"), tr("Неделя с ${fmtDayShort(s.week)}. Каждый понедельник – новые; пропущенная неделя ничего не отнимает.",
            "The week from ${fmtDayShort(s.week)}. New ones every Monday; a missed week takes nothing away."))
        Spacer(Modifier.height(6.dp))
        Weekly.tasks(s.week).forEach { t ->
            val p = Weekly.progress(s, t)
            val took = t.id in s.weekDone
            val ing = Weekly.gift(s.week, t.id)
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(if (Weekly.done(s, t)) C.teal.copy(alpha = 0.16f) else C.paper).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(t.name, style = T.bodyB)
                    Meter(p.toFloat() / t.goal, Modifier.padding(vertical = 4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${fmt(p)}/${fmt(t.goal)} · ", style = T.tiny)
                        Pic("pot_power", Modifier.size(16.dp)); Text("${Weekly.POWER}", style = T.tiny)
                        Pic(Book.ing(ing).pic, Modifier.size(16.dp)); Text("×${Weekly.GOODS}", style = T.tiny)
                    }
                }
                Spacer(Modifier.width(8.dp))
                when {
                    took -> Text("✓", style = T.h3.copy(color = C.teal))
                    Weekly.claimable(s, t) -> Btn(tr("Забрать", "Take"), small = true) { g.claimWeekly(t.id) }
                }
            }
        }
        // the chest of the week
        val opened = Weekly.CHEST in s.weekDone
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).framed(14.dp).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Pic("decor_chest", Modifier.size(44.dp), alpha = if (opened || Weekly.chestReady(s)) 1f else 0.5f)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(tr("Сундук недели", "The chest of the week"), style = T.bodyB)
                Text(if (opened) tr("Открыт. Новый – в понедельник.", "Opened. A new one on Monday.")
                    else tr("Все три испытания – +${Weekly.CHEST_POWER} силы, звёздный осколок ×${Weekly.CHEST_SHARDS} и подсказка к рецепту",
                        "All three trials – +${Weekly.CHEST_POWER} power, star shard ×${Weekly.CHEST_SHARDS} and a clue to a recipe"), style = T.tiny)
            }
            if (Weekly.chestReady(s)) Btn(tr("Открыть", "Open"), small = true) { g.claimChest() }
        }
    }
}
