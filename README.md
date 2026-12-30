# Venom

Мод для **Minecraft 1.20.1 (Fabric)**, в котором игрок может превратиться в **Венома** — симбиота.
Чёрная кожа, белые глаза и паучий знак на груди, усиленная сила и скорость, ядовитые удары и удар щупальцами.

English summary: a Fabric mod for Minecraft 1.20.1 that lets you bond with a symbiote and turn into **Venom** — black skin, venomous hits, tendril swipe and super strength/speed.

## Возможности

- **Превращение в Венома** — клавиша `V` или команда `/venom transform`.
- **Чёрный скин Венома** — генерируется в рантайме (никаких бинарных ассетов): белые глаза, клыки, паучий знак на груди.
- **Суперсила** — `Strength II`, `Speed II`, `Jump Boost II`, `Regeneration II`.
- **Ночное зрение, огнестойкость и дыхание под водой.**
- **Ядовитые удары** — атака накладывает на цель эффект яда: урон 1 каждые 20 тиков и замедление.
- **Удар щупальцами** — клавиша `G` или `/venom swipe`: замедление, слабость и отбрасывание всех врагов в радиусе 4 блоков перед вами, перезарядка 3 секунды.
- **Эссенция симбиота** — предмет, который можно скрафтить (4 паучьих глаза + эндер-жемчуг). Используйте его ПКМ, чтобы превратиться в Венома.
- Состояние сохраняется в NBT игрока: после перезахода и рестарта сервера вы остаётесь Веномом.

## Установка

1. Установите [Fabric Loader](https://fabricmc.net/use/installer/) для Minecraft 1.20.1.
2. Скачайте [Fabric API](https://modrinth.com/mod/fabric-api) для 1.20.1.
3. Соберите мод из исходников (инструкция ниже) — готовый файл появится в `build/libs/venommod-1.0.0.jar`.
4. Положите `.jar` мода и Fabric API в папку `mods`.

## Управление

| Действие | Клавиша | Команда |
|---|---|---|
| Превратиться / снять превращение | `V` | `/venom toggle` |
| Превратиться | — | `/venom transform` |
| Снять превращение | — | `/venom revert` |
| Удар щупальцами | `G` | `/venom swipe` |
| Статус | — | `/venom status` |

Клавиши можно переназначить в настройках управления (категория «Venom»).

Команды с аргументом игрока (`/venom transform <игрок>`, `/venom revert <игрок>`, `/venom status <игрок>`)
требуют прав оператора (уровень 2).

## Сборка из исходников

Требуется **JDK 17** и **Gradle 8.x**.

```bash
git clone https://github.com/lndtrkn-rgb/venom-mod.git
cd venom-mod

# если gradle-wrapper.jar отсутствует, сгенерируйте его:
gradle wrapper --gradle-version 8.7

./gradlew build          # готовый мод: build/libs/venommod-1.0.0.jar
```

Если Gradle установлен глобально, достаточно:

```bash
gradle build
```

Запустить тестовый клиент с модом:

```bash
./gradlew runClient
```

## Структура проекта

```
src/main/java/com/venommod/
├── VenomMod.java                 # точка входа, регистрация предметов и команд
├── api/VenomPlayer.java          # интерфейс состояния «я — Веном»
├── item/VenomItems.java          # эссенция симбиота
├── power/VenomPower.java         # превращение, эффекты, яд, удар щупальцами
├── command/VenomCommand.java     # команда /venom
├── mixin/MixinPlayerEntity.java  # хранение состояния в NBT игрока
├── mixin/client/MixinPlayerRenderer.java  # подмена скина игрока
└── client/
    ├── ClientMod.java            # клавиши V и G
    └── VenomSkin.java            # процедурная генерация чёрного скина Венома
```

## Версии

- Minecraft `1.20.1`
- Yarn mappings `1.20.1+build.10`
- Fabric Loader `0.15.11+`
- Fabric API `0.92.2+1.20.1`
- Java `17`

## Лицензия

MIT — см. [LICENSE](LICENSE).

Venom — персонаж Marvel. Это фан-мод, не связанный с Marvel Studios или Disney.
