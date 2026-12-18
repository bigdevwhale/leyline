# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.9.0] - 2026-12-18

### Added
- **Backup (#23):** «Save a copy» and «Load a copy» in Settings. The whole game – quarters, beasts, potions, the grimoire, trips – goes into one file you keep where you like. Loading shows what the copy holds against what you have now and asks before replacing; it waits until a ride is over, and the paired car stays this phone's own.

<!-- tg
Прогресс теперь можно сохранить в файл и загрузить обратно – в настройках, «Резервная копия»
Пригодится при переезде на новый телефон: перед загрузкой видно, что лежит в копии
-->

## [1.8.1] - 2026-12-12

### Fixed
- **The «Brew» button hid the stock (#23):** in the Grimoire's recipes the number of potions you already have sat where the button goes and vanished whenever a recipe could be brewed. Now «×2» is a badge on the bottle itself and always shows.

<!-- tg
В гримуаре кнопка «Сварить» больше не закрывает, сколько зелий уже есть: число теперь прямо на бутылочке
-->

## [1.8.0] - 2026-12-08

### Added
- **A letter to a quarter you can't reach goes elsewhere (#21):** «I can't get there – another quarter» under a resident's letter request, before or after taking it; that resident never names the quarter again.

### Fixed
- **Tower things stand where they belong (#20):** at night the room's desk is higher than the day's windowsill, so the lantern, chest, ball and mushrooms rise onto it; the clock and telescope stand on the floor, the clock taller than the telescope, the chest smaller, the books by the right-hand shelves.

<!-- tg
Если в квартал из письма никак не попасть – «Мне туда не попасть»: житель отправит письмо в другой и больше туда не попросит
Вещи в башне стоят на своих местах: ночью на столе, часы и телескоп на полу
-->

## [1.7.0] - 2026-12-04

### Changed
- **Requests are handed in on the way (#17, #19).** A resident's request that is ready is handed in by itself as you ride through their quarter – no stop, no tap. One can take up to six requests at once (it was three).
- **The tower is tidier (#14, #16, #18).** The lamp, the chest and the mushrooms stand on the windowsill and no longer cover the cauldron or the beast; the basket lies under the beast, as its bed.

<!-- tg
Просьбы жителей теперь сдаются сами, когда проезжаешь через их квартал – останавливаться не нужно
Можно взять до шести просьб сразу
Лампа, сундук и грибы переехали на подоконник, корзина – под зверя
-->

## [1.6.0] - 2026-12-02

### Added
- **A pause for the way (#11).** «Pause» on the ride's screen and in its notification: a change with a long wait no longer ends the ride. Nothing is counted while paused, it waits up to three hours and goes on by itself once you ride off. Five minutes before a ride would end by itself a notification asks whether it's a change, with «Pause» on it.
- **Location off is said at once (#13).** A ride started with the phone's location switched off says so in a loud notification and on its screen, with a button to the switch; a ride that wasn't counted says why.
- **The wizard's path.** Ten ranks, from Apprentice to Legend of the city, grow with everything you do – the beasts' kilometres, recipes, awakenings, spirit friends, residents, quarters, the tower. Each adds 3% to the power of rides and gives power and a clue to a recipe. Ranks earned before count at once.
- **Trials of the week.** Three small goals each week (ride 30 km, three rides after sunset, two new quarters, brew two potions…), each giving power and an ingredient; all three open the chest of the week. A star in the tower opens them.
- **Four new elixirs:** the luck potion (a surprise of the road for sure), the guiding wisp (three of what you're shortest of), owl's sight (moon dust by day too) and the bottled storm (one more of everything the road brought).
- **More on the road:** a rainbow after the rain, the old town whispering at night, a spirit friend seeing you a little way; and eight more names for the cauldron's duds.

### Changed
- **Warm duds show in the recipes (#12).** A set that is one ingredient short of an unfound page now shows on that page as «copper + resin + ?», duds made before too. The last ingredient is still found in the cauldron.

<!-- tg
Поездку можно поставить на паузу – на пересадке она больше не закончится сама; за 5 минут до автозавершения придёт напоминание
Если геолокация выключена, приложение сразу скажет об этом и предложит включить
«Почти» удачные опыты теперь видны в рецептах: «медь + живица + ?»
Новое: звания чародея, испытания недели с сундуком и четыре новых эликсира
-->

## [1.5.0] - 2026-11-29

### Changed
- **A friend's thanks (#10).** A spirit given its gift once more no longer hands back more of the gift's own ingredient: it gives 40 power and two of each of the two ingredients you're shortest of among those the gift doesn't use. The spirit's card says which beforehand.
- **Beasts awaken sooner, and the way is shown (#9).** Stages need 20, 80 and 300 km (were 25, 120, 500), the potions 80, 200 and 500 power (were 100, 300, 800). The awakening recipe is told once the beast is ready – no longer a find left to chance in the cauldron – and the stable shows the potion's ingredients with what you have, where each is found, and the power it takes, so it can be gathered while the beast grows.

<!-- tg
Духи теперь благодарят за подарок тем, чего у вас меньше всего, а не тем же ингредиентом
Звери пробуждаются быстрее, а в конюшне видно, что нужно для зелья и где это взять; рецепт открывается сам, когда зверь готов
-->

## [1.4.0] - 2026-11-26

### Added
- **Gifts for friends.** A spirit that is already your friend takes its gift again: brew it once more and tap «Give» on its page for +40 power and four of its ingredient. A gift brewed twice no longer lies in stock for nothing.

<!-- tg
Духи-друзья снова принимают дары: сварите подарок ещё раз и получите силу и горсть ингредиента духа
-->

## [1.3.0] - 2026-11-26

### Added
- **Every experiment is kept.** The grimoire has a «Trials» page: each dud with its name and the cauldron's hint, the warmest first, so a set is never forgotten or tried twice. The hint is counted against what's still unfound, so it stays true as the grimoire fills (#5, #8).
- **Clues to recipes.** Each of a spirit's first three requests, every beast's awakening and the end of a resident's story tell one ingredient of a recipe not found yet («one of the elixirs takes wind»). The grimoire shows such pages as «? + wind + ?». The last ingredient of a page is never told – it is still found in the cauldron (#6).
- **From where to where.** The road journal and a ride's card show the quarters a ride went from and to, the time it ended, and what it brought; an hourglass in the tower opens the journal (#7).

### Fixed
- **Messages no longer cover each other.** When one tap said several things at once (a reward, a clue, a full page), only the last was seen; they now come one after another.

<!-- tg
Гримуар запоминает все опыты: брак, его название и подсказку котла – на странице «Опыты»
Духи, звери при пробуждении и жители теперь дают подсказки к рецептам: какой ингредиент идёт в ещё не найденное зелье
Дневник дорог открывается песочными часами в башне и показывает, откуда и куда была поездка
-->

## [1.2.0] - 2026-11-26

### Added
- **Residents with long errands.** Twelve townsfolk settle in the quarters you ride through often (three rides and more), one each. Every one has a little story in three requests with no deadline: carry a letter to a quarter 2–8 km away (it counts when you ride through, and you can report from anywhere), bring ingredients, ride somewhere at least 5 km off and come back, or bring an elixir from the cauldron – the youngest daughter's «little scarlet flower». Up to three at a time; rewards of 50, 90 and 160 power and the quarter's own ingredient. Finished stories go into the book of thanks. A scroll in the tower opens them, and a quarter's page shows its resident.
- **Full pages of the grimoire.** Every recipe of a kind found gives 250 power once and a lasting favour: elixirs work one ride longer, beasts grow 10% faster, wards give one more, friendly spirits give two. Every recipe – the title «Keeper of the grimoire» and 1000 power. Pages filled before count too.
- **Change a quarter's kind by hand.** On a quarter's page: the first change is free, later ones cost 300 power. The map never overrules a kind you picked.
- **Forget a sanctum.** A stray place (a one-off stop, an old job) can be let go at the bottom of its page, ward and all; rides from it again awaken it anew.

### Fixed
- **Far fewer «gardens».** Lawns and meadows are everywhere – between blocks, along roads, round runways – and turned most of a city into gardens. Only parks, gardens and woods count now, and airports are «Gates».

<!-- tg
Новое: жители кварталов с долгими поручениями без срока – письма, ингредиенты, дальние поездки и «аленький цветочек»
За заполненную страницу гримуара – сила и подарок навсегда, за все рецепты – звание «Хранитель гримуара»
Вид квартала можно сменить вручную, лишнее святилище – забыть
Исправлено: кварталы реже оказываются «садами», аэропорты теперь «Ворота»
-->

## [1.1.2] - 2026-11-25

### Fixed
- **A long ride is no longer cut short.** A ride ended itself after 8 minutes without a good position, so a long jam or a stretch where the GPS went quiet lost the rest of the ride (25 km counted as 3). It now waits 20 minutes standing still (as long as a jam counts), 45 minutes when the phone hears no satellites at all, and rough positions that show the ride moving keep it going. The ride still ends where it last moved (#1).

<!-- tg
Исправлено: долгая поездка больше не обрывается сама через 8 минут. Теперь она ждёт 20 минут на месте и 45 минут, если пропал GPS, а заканчивается там, где вы остановились
-->

## [1.1.1] - 2026-11-25

### Added
- **Storm water and hoarfrost where the weather never brings them.** A strong wind (30 km/h and up) gives storm water, a cold night (+10° and below) gives hoarfrost, and the cauldron distils 4 of one ingredient into one of the sky's: storm water, hoarfrost or sun amber (#3).

### Fixed
- **The metro's stations load.** The busy public map servers rarely answered the old heavy question in time; the stations are now asked with a light one, given time, loaded ahead at start and kept for a month. The picker says what went wrong and can try again (#4).
- **«Reading the map along the way» no longer spins forever.** A slow answer kept the request hanging past its time limit, and a reading cut short when the app was closed was never tried again.
- **The text at the bottom is readable.** The floating dock no longer covers the last lines on phones with on-screen buttons (#2).

<!-- tg
Станции метро снова загружаются, а если карта не ответила – можно попробовать ещё раз
Грозовая вода и иней теперь есть и там, где не бывает дождя и снега: от сильного ветра, холодной ночью и перегонкой в котле (4 одинаковых → 1)
Исправлено: «Читаем карту вдоль пути» больше не крутится бесконечно, а текст внизу экрана не прячется под панелью
-->

## [1.1.0] - 2026-11-24

### Changed
- **The metro needs no GPS.** A ride by metro takes one position at the entrance and one at «Arrived», and the GPS sleeps in between instead of hunting for satellites under the ground. When a position can't be found, the station is picked from a list of the city's stations (from OpenStreetMap, nearest first, with search).

### Fixed
- **Long metro rides are no longer lost.** With no fixes under the ground, a metro ride ended itself after eight minutes at the entrance and was thrown away as too short. It now waits for the exit.

<!-- tg
Метро без GPS: приложение отмечает вход и выход, а между ними не тратит батарейку. Если сигнала нет – станцию можно выбрать из списка
Исправлено: поездки в метро дольше 8 минут больше не пропадают
-->

## [1.0.1] - 2026-11-22

### Fixed
- **A quarter keeps the kind it was visited with.** When the map servers didn't answer, a quarter got a stand-in kind, and the real answer later could turn a morning's «riverside» into evening «gardens» – with another spirit and other requests. A kind already seen on a visit now stays.

<!-- tg
Исправлено: квартал больше не меняет вид после того, как вы в нём побывали – его дух и просьбы остаются прежними
-->

## [1.0.0] - 2026-11-22

First release.

- Rides by car, bus, tram, underground, bike or as a passenger gather eighteen ingredients from the road itself (speed, jams, weather, night, twilight, the underground, new places) and from what lies along the route in OpenStreetMap.
- A cauldron for experiments: recipes are found by guessing their ingredients, with warm/cold hints; twenty-four recipes – elixirs, awakenings, wards, spirit gifts and three wonders.
- Five beasts, one per kind of ride, that grow from baby to ancient and earn traits from how you ride.
- The map of power: 250 m cells, paths that grow into great lines with rides, knots, underground dashes, sanctums with wards.
- Real districts become quarters of eight kinds, each with a spirit and four requests; long empty stretches get quarters of their own.
- The omen of the day, the blooming quarter of the week, road surprises, twelve cosy things for the tower.
- Nothing to tap while driving; a notification when the phone connects to your car; a quick-settings tile.
- Russian and English, light and dark themes.

<!-- tg
Новое приложение: ездите по городу как обычно, а дорога приносит ингредиенты для зелий
Рецепты нужно угадать, бросая ингредиенты в котёл. У каждого транспорта свой зверь, у каждого квартала – свой дух
За рулём ничего нажимать не нужно – всё собранное ждёт после стоянки
-->
