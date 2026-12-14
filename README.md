# PrankClient (Fabric 1.21.11)

Клиентский мод для розыгрышей на СВОЁМ сервере.

## Модули
Fight: KillAura, TriggerBot, AutoTotem
Movement: Fly, Speed, Sprint, Bhop, Strafe, Spider, Jesus, WaterSpeed, Glide, Sneak
Render: Fullbright, ESP, HUD
Player: AutoRespawn, ChestStealer, NoBadEffects
Misc: Spin, Dance, AntiAFK

## Управление
- Клавиша меню: Right Shift (настраивается в Управлении, категория PrankClient)
- Без клавиатуры (телефон): команда `/pc` открывает меню, `/pc toggle fly` включает модуль

## Сборка
Нужна Java 21.
- На компьютере: `gradle build` -> jar в build/libs/
- Через GitHub: залей проект в репозиторий, вкладка Actions -> build -> Artifacts

## Установка в Zalith Launcher 2
1. Создай версию 1.21.11 с Fabric Loader
2. Положи prankclient-1.0.0.jar и Fabric API в папку mods этой версии
