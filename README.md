<div align="center">

# AntiKiller

[English](README.md) · [Русский](README.ru.md)

**Paper anti-cheat with 17 checks, a live staff dashboard, PacketEvents integration and SQLite history.**

[![Build](https://github.com/twiks228/AntiKiller/actions/workflows/build.yml/badge.svg)](https://github.com/twiks228/AntiKiller/actions/workflows/build.yml)
![Java](https://img.shields.io/badge/JDK-21-187F86)
![Paper](https://img.shields.io/badge/Paper-1.21.4_API-3959A3)
![Version](https://img.shields.io/badge/version-0.8.0-7953BD)

[Download AntiKiller-0.8.0.jar](https://github.com/twiks228/AntiKiller/releases/download/v0.8.0/AntiKiller-0.8.0.jar) · [Releases](https://github.com/twiks228/AntiKiller/releases) · [YAML](src/main/resources) · [Issues](https://github.com/twiks228/AntiKiller/issues)

</div>

**Compatibility.** Targets Java 21. Startup verified on RiftCore 26.4.1 (Paper, Java 25). This smoke test does not cover all in-game behavior.

## First run

1. Install a [Spigot PacketEvents build](https://github.com/retrooper/packetevents/releases) supporting your Minecraft version. Minecraft 26.4.1 requires protocol 779. The startup test used [build 992](https://ci.codemc.io/job/retrooper/job/packetevents/992/) of 2.15.2-SNAPSHOT. Release 2.15.1 stops at 26.4.0.
2. Stop the server, back up plugins/AntiKiller, put one AntiKiller JAR in plugins and restart. Run `/ak status`.
3. Grant moderators `antikiller.staff`. With J2KPerms use `/j2k node moderator allow antikiller.staff` for an existing group.
4. Open `/ak menu`. Players are sorted by total active violation level (VL). Left-click for details or right-click for history. Use the clock to refresh and arrows to change pages.

## Reading alerts

Each flag adds one VL to its check. Every second the configured decay is subtracted. Staff receive alerts at alert-vl subject to the delay. Review evidence manually. Latency, low TPS, terrain and custom effects may produce false positives.

| Command | Purpose |
| --- | --- |
| `/ak help` | Show available actions |
| `/ak menu` | Browse up to 45 online players per page |
| `/ak alerts` | Toggle alerts persistently |
| `/ak info Steve` | Active VL and ping |
| `/ak logs Steve 2` | Second history page, ten records per page |
| `/ak status` | TPS and check health. A check stops after 20 errors |
| `/ak reload` | Validate settings, apply them and reset error counts |

Grant `antikiller.reload` separately. The `antikiller.bypass` exemption is off even for operators by default. In auto mode staff help follows the client locale.

## Configuration

Merge these settings into [config.yml](src/main/resources/config.yml). Keep observation mode while tuning. No automatic bans are issued. With setback enabled some movement checks can reposition a player.

```yaml
language: auto
alert-delay-seconds: 5
log-keep-days: 14
disabled-worlds: [lobby]
setback: false
checks:
  reach: {enabled: true, alert-vl: 2, decay: 0.05, margin: 0.4}
```

| Category | Checks |
| --- | --- |
| PvP | reach, walls, angle, killaura, autoclicker |
| Movement | speed, fly, nofall, velocity, boatfly, terrain |
| Packets | timer, badpackets |
| Blocks | scaffold, fastbreak, fastplace, nuker |

SQLite stores names, UUIDs, timestamps, locations and diagnostics in plugins/AntiKiller/logs.db. Restrict access to that file. Retention runs on startup. Setting log to false turns off console flags only. Check the console if configuration validation fails.

## Build from source

Extract the entire project including .mvn. Install JDK 21 or newer. The first build requires internet access. On Windows double-click build.cmd or run the wrapper from the directory containing pom.xml.

| Windows PowerShell | Linux / macOS |
| --- | --- |
| `.\mvnw.cmd clean package` | `sh ./mvnw clean package` |

The JAR is written to target. Files in src/main/resources supply defaults for new installations. Edit the working YAML under plugins on your server.

Run the standalone physics and transaction checks from the project root

```sh
javac -d out src/main/java/dev/antikiller/Physics.java src/main/java/dev/antikiller/Transactions.java src/test/PhysicsTest.java
java -cp out PhysicsTest
```
