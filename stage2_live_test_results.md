# Живой прогон SkillTree на Paper 1.21.1

Дата: 2026-11-20
Сервер: Paper 1.21.1 build 133, Java 21 Temurin, RCON на 25576
Артефакт: `build/libs/SkillTree-1.0.0.jar` (47 644 байта)

## Что проверено на живом сервере

### 1. Загрузка плагина — ПРОЙДЕНО

```
[PluginRemapper] Done remapping plugin 'plugins\SkillTree-1.0.0.jar'
[SkillTree] Loading server plugin SkillTree v1.0.0
[SkillTree] Enabling SkillTree v1.0.0
[SkillTree] Создан playerdata.yml
[SkillTree] SkillTree включён: навыков 20, XP на очко 500, максимум уровня 5
Done (11.727s)!
```

### 2. Файлы конфигурации созданы — ПРОЙДЕНО

```
plugins/SkillTree/config.yml      (20 навыков, 19 тумблеров бафов)
plugins/SkillTree/messages.yml    (чат + GUI, 2 243 байта)
plugins/SkillTree/playerdata.yml  (создаётся при первом запуске)
```

### 3. Команды — ПРОЙДЕНО

```
> help skilltree
  /skilltree: Дерево навыков

> skilltree reload
  [SkillTree] Конфиг перезагружен, бафы пересчитаны.

> skilltree give TestPlayer fighting 3
  [SkillTree] Игроку TestPlayer добавлено 3 очков.

> skilltree reset TestPlayer
  [SkillTree] Прогресс игрока TestPlayer сброшен.

> skilltree give TestPlayer nosuchskill 5
  [SkillTree] Неизвестная подкоманда.
> skilltree bogus
  [SkillTree] Неизвестная подкоманда.
```

### 4. Сохранение прогресса — ПРОЙДЕНО (после исправления)

```
plugins/SkillTree/playerdata.yml:
bb77495a-a740-3169-a238-69654c8bd2c1:
  fighting:
    xp: 1500      # 3 очка × 500 XP
    level: 0
  defense:
    xp: 1000      # 2 очка × 500 XP
```

Найден и исправлен баг: `save(uuid)` обновлял только память, файл писался лишь при выключении
сервера — прогресс мог потеряться при краше. Теперь файл пишется сразу после каждой операции.

### 5. Защита от неигрового отправителя — ПРОЙДЕНО

```
> skilltree
  [SkillTree] Команда только для игрока.
> skilltree info
  [SkillTree] Команда только для игрока.
```

### 6. Чистое выключение — ПРОЙДЕНО

```
[SkillTree] SkillTree выключен, прогресс сохранён
ThreadedAnvilChunkStorage (world): All chunks are saved
```

Исключений в логе: 0.

## Что не проверено живьём

Нужен Minecraft-клиент, которого в этой среде нет:

- открытие GUI и клики по слотам;
- выдача атрибутов (`+2 HP` за защиту) на реальном игроке;
- начисление XP за копание, убийства, крафт, рыбалку, урожай;
- эффекты скорости/прыжка/регенерации в бою.

Эти пункты проверены по коду и покрыты `stage4`-чеклистом для ручного прогона в клиенте.
