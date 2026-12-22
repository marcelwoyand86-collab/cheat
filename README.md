# Utility Menu (Fabric, Minecraft 1.21.4)

Öffnen im Spiel mit **Rechtsshift** (Taste änderbar unter Steuerung).

Funktionen: Fullbright, Fly, Sprint-Boost, Zeit (Tag/Nacht), Wetter (Klar/Regen), Heilen + Sättigung.
Zeit, Wetter, Heilen und Fly funktionieren nur im Einzelspieler. Nicht auf fremden Servern verwenden.

## Mod bauen (am einfachsten: GitHub)
1. Neues GitHub-Repository erstellen und den Inhalt dieses Ordners hochladen.
2. Tab "Actions" öffnen, "Build Mod" läuft automatisch.
3. Nach ca. 3 Minuten unter "Artifacts" `utilitymenu-jar` herunterladen und entpacken.

## Oder lokal
Java 21 und Gradle 8.12+ installieren, dann im Ordner: `gradle build`
Die Datei liegt danach in `build/libs/utilitymenu-1.0.0.jar`.

## Installieren
- Fabric Loader 0.16.10+ für Minecraft 1.21.4 installieren (fabricmc.net)
- Fabric API 0.119.4+1.21.4 in den `mods`-Ordner legen
- `utilitymenu-1.0.0.jar` ebenfalls in den `mods`-Ordner legen
