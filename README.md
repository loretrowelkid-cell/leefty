# Leefty

Fabric-Mod (Client) mit Herbst-Menü, HUD und Render-Modulen. Gedacht für Singleplayer und eigene Testserver.

## Versionen

| Komponente | Version |
|---|---|
| Minecraft | 1.21.11 |
| Fabric Loader | 0.18.1 |
| Fabric API | 0.141.6+1.21.11 |
| Fabric Loom | 1.14-SNAPSHOT |
| Mappings | Mojang (official) |
| Java | 21 |
| Gradle | 9.3.0 |

## Bauen und starten

1. JDK 21 installieren.
2. Wrapper einmalig erzeugen (benötigt installiertes Gradle 9.3+): `gradle wrapper --gradle-version 9.3.0`
   Alternativ das Projekt in IntelliJ IDEA öffnen, das richtet Gradle selbst ein.
3. Spiel direkt aus dem Projekt starten: `./gradlew runClient`
4. Mod-JAR bauen: `./gradlew build`, Ergebnis in `build/libs/leefty-1.0.0.jar`. Die JAR zusammen mit Fabric API in den `mods`-Ordner legen.

Falls Loom `1.14-SNAPSHOT` nicht aufgelöst wird, die Plugin-Version in `build.gradle` auf die aktuelle von https://fabricmc.net/develop/ setzen. Das gilt genauso für `loader_version` und `fabric_api_version` in `gradle.properties`.

## Bedienung

- **Right Shift** öffnet und schließt das Menü (in den Minecraft-Steuerungen unter „Leefty“ änderbar).
- Linksklick auf ein Modul schaltet es um, Rechtsklick oder `+` klappt die Einstellungen auf.
- **Edit HUD** (links unten im Menü): HUD-Elemente per Maus verschieben, ESC oder „Done“ beendet.
- **Config**: Profile speichern, laden, löschen. Den Namen in die Suchleiste tippen. Profile liegen in `config/leefty/profiles/`. Das Profil `default` wird beim Start geladen und beim Beenden gespeichert.

## Struktur

```
src/main/java/com/leefty/
  Leefty.java, LeeftyClient.java      Konstanten, Einstiegspunkt (Keybind, HUD, Welt-Rendering)
  event/        EventBus, Tick-/Render2D-/Render3DEvent
  module/       Module, HudModule, ModuleManager, Category
  setting/      Bool-, Number-, Mode-, ColorSetting
  config/       ConfigManager (JSON-Profile)
  render/       ShapeRenderer (Boxen/Outlines durch Wände)
  util/         Colors, ChunkAnalyzer
  gui/          LeeftyScreen, LeafField, Gfx
  modules/      combat, movement, render, player, misc, hud
```

Neues Modul: Klasse von `Module` (oder `HudModule`) ableiten, Settings mit `add(...)` anlegen, Events mit `listen(...)` abonnieren und in `ModuleManager.init()` registrieren.

## Hinweise zu einzelnen Modulen

- Das Projekt kommt ohne Mixins aus. Alles läuft über Fabric-API-Events und Spieloptionen.
- **FreeCam** ist ein Noclip-Flug des Spielers mit optionaler Rückkehr zum Startpunkt, keine losgelöste Kamera.
- **ItemOutline** zeichnet den Umriss um den gehaltenen Gegenstand in der Hotbar, nicht in der 3D-Hand.
- **FastBreak**, **Flight**, **Step** wirken clientseitig und sind für Singleplayer und eigene Testserver gedacht.
- **SusChunks** bewertet Chunks über Block-Entities (Shulker 5, Truhe/Fass 2, Spawner 3, Rest 1). Natürliche Strukturen wie Dörfer können den Schwellwert überschreiten, der ist einstellbar.
