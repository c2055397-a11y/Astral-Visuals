# Astral-Visuals

Визуальный мод для Minecraft 1.16.5 (Forge 36.2, Java 8). Только клиентские визуалы.

## Управление
- **Правый Shift** — меню; печатай, чтобы искать
- ЛКМ — вкл/выкл, ПКМ — настройки, средняя кнопка — назначить клавишу (Delete — убрать)
- **Двигать HUD** — перетащить элементы мышью
- **C** — зум

## Модули
- HUD: Watermark, TargetHUD, Coords
- Visuals: KillEffect, Trails, BlockOverlay, Atmosphere, JumpCircles, TargetESP
- Misc: CustomSound, LowHpOverlay
- Utils: HitCounter, FpsBoost, Fullbright, Zoom

## Как добавить модуль
1. Создай класс в `modules/...`, наследуй `Module` (или `HudModule`).
2. Добавь `new ТвойМодуль()` в список `core/ModuleManager.MODULES`.
Меню, настройки и сохранение подхватят его сами.

## Как получить .jar
**Actions** → последний запуск **build** → **Artifacts** → `astralvisuals-jar`.

На серверах сначала проверь правила.
