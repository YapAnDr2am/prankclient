# PrankClient (Fabric 1.21.11)

Клиентский мод для розыгрышей на СВОЁМ сервере.

## Модули
- Fight: KillAura, TriggerBot, BowAimbot, AutoCrystal, AutoClicker, AutoTotem, Criticals, AntiKnockback
- Movement: Fly, Speed, Sprint, Bhop, Strafe, Spider, Jesus, WaterSpeed, Glide, FastLadder, Sneak, NoSlowDown, InventoryMove
- Render: Fullbright, ESP, Tracers, NameTags, HUD
- World: XRay, FreeCam, NoWeather, NoHurtCam
- Player: AutoRespawn, ChestStealer, NoBadEffects, NoFall, AutoArmor, AutoRefill, AutoFish
- Misc: Spin, Dance, AntiAFK, AutoWalk

## Управление
- Меню: клавиша (по умолчанию Right Shift, меняется кнопкой справа сверху в самом меню) или команда `/pc`
- `/pc toggle fly` - включить/выключить модуль, `/pc reload` - перерисовать чанки (для XRay)
- Бинд на каждый модуль: Настройки - Управление - PrankClient
- Настройки сохраняются в config/prankclient.json

## Сборка
Нужна Java 21: `gradle build` -> jar в build/libs/, либо GitHub Actions (вкладка Actions -> Artifacts).

## Установка
Fabric Loader 1.21.11 + Fabric API + prankclient-1.0.0.jar в папку mods.
