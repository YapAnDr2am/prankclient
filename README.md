# PrankClient

Клиентский Fabric-мод для Minecraft Java 1.21.11 с меню в стиле чит-клиентов.
Сделан для розыгрышей и тестов на своём сервере. Работает на ПК и на Android
через Zalith Launcher 2.

> Мод рассчитан на собственные серверы. На чужих серверах с античитом за него
> можно получить бан, ответственность на тебе.

## Модули

| Категория | Модули |
|---|---|
| Fight | Targets, KillAura, TriggerBot, BowAimbot, AutoCrystal, AutoClicker, AutoTotem, AutoPot, AutoWeapon, AutoBlock, WTap, Criticals, AntiKnockback |
| Movement | Fly, Speed, Sprint, Bhop, Strafe, Spider, Jesus, WaterSpeed, Glide, FastLadder, Sneak, NoSlowDown, InventoryMove, HighJump, LongJump, AntiVoid |
| Render | Fullbright, ESP, Tracers, NameTags, BlockESP, StorageESP, ItemESP, Trajectories, Waypoints, Breadcrumbs, BlockHighlight |
| Visual | HitEffects, DamageNumbers, Aura, Trail, JumpCircles, Tint |
| HUD | HUD, Keystrokes, Stats, ArmorHUD, EffectsHUD, Crosshair, LowHealth |
| World | XRay (руды и лава), FreeCam, FreeLook, NoFog, NoWeather, NoHurtCam, Scaffold, Nuker, AutoTool, AutoFirework |
| Player | AutoRespawn, ChestStealer, NoBadEffects, NoFall, AutoArmor, AutoRefill, AutoFish, AutoEat, AutoChorus, AutoSort |
| Misc | Spin, Dance, AntiAFK, AutoWalk, PerfMode, ChatFilter, ChatTime, PlayerAlert, AutoMessage |

NoWeather, NoSlowDown, FreeCam, AutoFish и BowAimbot экспериментальные.

## Меню

- Открывается клавишей (по умолчанию Right Shift) или командой `/pc`.
- Поиск по модулям, прокрутка (тяни пустое место), тап по заголовку сворачивает панель.
- У каждого модуля в раскрытой части есть строка **Bind**: нажми и затем клавишу (ПКМ снимает бинд).
- Кнопки сверху: клавиша меню, цветовая тема, размер меню (мелкий, обычный, крупный), редактор HUD.
- Редактор HUD: все элементы (вотермарка, координаты, список модулей, клавиши, броня, эффекты, счётчики) перетаскиваются пальцем.
- Настройки-списки: ESP (стиль рамок), KillAura (приоритет цели).

## Команды

- `/pc toggle <модуль>` включает и выключает модуль.
- `/pc targets on|off` режим целей: бить только игроков из списка `/pc target`.
- `/pc friend|target|ignore add|remove|list <ник>` списки друзей, целей и игнора.
- `/pc inspect` данные о существе под прицелом (для настройки фильтра NPC).
- `/pc config save|load|delete|list <имя>` профили настроек модулей.
- `/pc wp add|remove|list <имя>` и `/pc mark` метки на местности (точка смерти ставится сама).
- `/pc automsg add|remove|list` список сообщений для AutoMessage (триггеры и порядок — в меню).
- `/pc chat add|remove|list <слово>` слова для ChatFilter (скрывает рекламу сервера).
- `/pc block add|remove|list <блок>` список блоков для BlockESP (например, `diamond_block`).

## Режим производительности

Модуль **PerfMode** одним переключателем снижает частицы, облака, дальность прорисовки и тени.
Прежние значения возвращаются при выключении.

## Сборка

Нужна Java 21: `gradle build` создаёт jar в `build/libs/`.
Либо запусти сборку во вкладке Actions: jar будет в Artifacts.

## Установка

Fabric Loader для 1.21.11, Fabric API и `prankclient-<версия>.jar` в папку `mods`.
Настройки сохраняются в `config/prankclient.json`.

## Известные ограничения

- FreeLook экспериментальный: тело и прицел остаются смотреть туда, куда было направлено до включения.
- NoFog и FreeCam используют низкоуровневые правки рендера; если после обновления игры они перестанут работать, это нормально для таких правок.
- Пока AutoEat или AutoChorus держат еду в руке, боевые модули (KillAura, TriggerBot, AutoClicker) не бьют, чтобы не атаковать едой вместо оружия.
