<div align="center">

# AntiKiller

[English](README.md) · [Русский](README.ru.md)

**Панель /ak menu, страницы журнала, просмотр активных сигналов и проверка настроек при перезагрузке. Требуется PacketEvents.**

[![Build](https://github.com/twiks228/AntiKiller/actions/workflows/build.yml/badge.svg)](https://github.com/twiks228/AntiKiller/actions/workflows/build.yml)
![Java](https://img.shields.io/badge/JDK-21-187F86)
![Paper](https://img.shields.io/badge/Paper-1.21.4_API-3959A3)
![Version](https://img.shields.io/badge/version-0.8.0-7953BD)

[Скачать AntiKiller-0.8.0.jar](https://github.com/twiks228/AntiKiller/releases/download/v0.8.0/AntiKiller-0.8.0.jar) · [Релизы](https://github.com/twiks228/AntiKiller/releases) · [YAML](src/main/resources) · [Issues](https://github.com/twiks228/AntiKiller/issues)

</div>

**Совместимость.** Сборка под Java 21. Проверен запуск на RiftCore 26.4.1 (Paper, Java 25). Проверка запуска не охватывает все игровые сценарии.

## Первое подключение

1. Установите [PacketEvents для Spigot](https://github.com/retrooper/packetevents/releases), соответствующий версии Minecraft. Для 26.4.1 нужна поддержка протокола 779. В тесте использована [сборка 992](https://ci.codemc.io/job/retrooper/job/packetevents/992/) 2.15.2-SNAPSHOT. Версия 2.15.1 поддерживает только до 26.4.0.
2. На остановленном сервере сохраните копию plugins/AntiKiller и положите один JAR AntiKiller в plugins. Перезапустите сервер и проверьте `/ak status`.
3. Разрешите модераторам `antikiller.staff`. Для назначения через J2KPerms выполните `/j2k node moderator allow antikiller.staff` для существующей группы.
4. Откройте `/ak menu`. Игроки отсортированы по сумме активных уровней нарушений (VL). ЛКМ открывает детали, ПКМ — журнал. Часы обновляют список, стрелки переключают страницы.

## Как читать сигналы

Один сигнал увеличивает VL конкретной проверки на единицу. Каждую секунду значение уменьшается на decay. При достижении alert-vl персонал получает уведомление с учётом задержки. Это повод проверить ситуацию вручную. Высокий пинг, низкий TPS, особенности карты и сторонние эффекты могут исказить результат.

| Команда | Назначение |
| --- | --- |
| `/ak help` | Список действий |
| `/ak menu` | Панель онлайн-игроков, до 45 на странице |
| `/ak alerts` | Переключить уведомления. Выбор сохраняется |
| `/ak info Steve` | Текущие VL и пинг |
| `/ak logs Steve 2` | Вторая страница истории, по 10 записей |
| `/ak status` | TPS и состояние проверок. После 20 ошибок проверка отключается |
| `/ak reload` | Проверить и применить конфиг, сбросить счётчики ошибок |

`antikiller.reload` отвечает за перезагрузку. `antikiller.bypass` исключает из основных проверок и по умолчанию выключено даже у OP. Подсказки EN/RU выбираются по локали клиента при language: auto.

## Настройка

Измените существующие поля в [config.yml](src/main/resources/config.yml). В примере оставлен режим наблюдения. Автоматических банов нет. При setback: true некоторые проверки движения могут вернуть игрока на предыдущую позицию.

```yaml
language: auto
alert-delay-seconds: 5
log-keep-days: 14
disabled-worlds: [lobby]
setback: false
checks:
  reach: {enabled: true, alert-vl: 2, decay: 0.05, margin: 0.4}
```

| Категория | Проверки |
| --- | --- |
| PvP | reach, walls, angle, killaura, autoclicker |
| Движение | speed, fly, nofall, velocity, boatfly, terrain |
| Пакеты | timer, badpackets |
| Блоки | scaffold, fastbreak, fastplace, nuker |

SQLite хранит имена, UUID, время, координаты и диагностику в plugins/AntiKiller/logs.db. Ограничьте доступ к файлу. Очистка выполняется при запуске. log: false отключает вывод сигналов в консоль, запись в SQLite продолжается. При неверном формате настроек проверьте консоль.

## Сборка из исходников

Распакуйте исходники полностью, включая .mvn. Установите JDK 21 или новее. При первой сборке нужен интернет. На Windows дважды щёлкните build.cmd или выполните команду в каталоге pom.xml.

| Windows PowerShell | Linux / macOS |
| --- | --- |
| `.\mvnw.cmd clean package` | `sh ./mvnw clean package` |

JAR появится в папке target. Файлы в src/main/resources задают значения для новых установок. Меняйте рабочие настройки в plugins на сервере.

Для запуска проверок физики и задержек из корня проекта

```sh
javac -d out src/main/java/dev/antikiller/Physics.java src/main/java/dev/antikiller/Transactions.java src/test/PhysicsTest.java
java -cp out PhysicsTest
```
