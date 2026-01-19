# My City Spiel – Spielanleitung und Projektsetup

## 1. Spielkonzept

**My City** ist ein rundenbasiertes Stadtplanungsspiel auf einem 11×11-Gitterfeld. Spieler platzieren Bäume und Steine auf verschiedenen Terrainen, um Punkte zu sammeln und ihre Stadt optimal auszubauen. Das Spiel unterstützt Einzelspieler- und Mehrspielermodus.

## 2. Spielmechaniken

### 2.1 Das Spielfeld

Das Spielfeld besteht aus 121 Feldern (11×11). Jedes Feld hat folgende Eigenschaften:

- **Terrain**: Grasland (Grass), Berg (Mountain), Wasser (Water) oder Fluss (River)
- **Objekte**: Baum (Tree) oder Stein (Rock)
- **Besatzungsstatus**: Besetzt (occupied) oder unbesetzt (unoccupied)

### 2.2 Platzierungsregeln

Beim Platzieren eines Objekts gelten folgende Einschränkungen:

- **Grenzen**: Objekte müssen innerhalb des Spielfelds liegen
- **Überlappung**: Auf einem Feld kann nur ein Baum ODER ein Stein sein
- **Terrain**: Bäume und Steine können nur auf Grasland platziert werden
- **Flussregeln**: Der erste Spielzug muss ein Feld berühren, das an den Fluss angrenzt
- **Flusskreuzung vermeiden**: Neue Platzierungen dürfen die Flussgrenze nicht kreuzen

### 2.3 Punktesystem

Nach jeder Runde werden die Punkte wie folgt berechnet:

- **Bäume**: +1 Punkt pro Baum auf Grasland
- **Steine**: -1 Punkt pro Stein auf Grasland
- **Leeres Grasland**: -1 Punkt für jedes unbesetzte Grasfeld

**Beispiel**: Mit 5 Bäumen, 2 Steinen und 50 unbesetzten Grasfeldern beträgt die Punktzahl:
```
5 × 1 + 2 × (-1) + 50 × (-1) = 5 - 2 - 50 = -47 Punkte
```

Ziel ist es, die Punktzahl zu maximieren (näher an 0 oder positiv).

## 3. Projektaufbau und Installation

### 3.1 Systemvoraussetzungen

- **Java Development Kit (JDK)**: Version 11 oder höher
- **Gradle**: Version 7.x oder höher (wird mit dem Wrapper bereitgestellt)
- **Git**: Zur Versionskontrolle
- **Betriebssystem**: Windows, macOS oder Linux

### 3.2 Projektstruktur

```
my-city-spiel-ws-se-project/
├── core/                    # Gemeinsame Spiellogik
│   ├── src/main/java/       # Hauptquellcode
│   │   └── com/yassine/mycity/
│   │       ├── world/       # Spielwelt (Board, Terrain, etc.)
│   │       ├── rules/       # Platzierungsregeln (PlacementValidator)
│   │       ├── gfx/         # Grafikkomponenten
│   │       └── ... 
│   └── src/test/java/       # Unit Tests
│       └── com/yassine/mycity/
│           ├── BoardTest.java
│           ├── PlacementValidatorTest.java
│           └── ScoringTest.java
│
├── lwjgl3/                  # Desktop-Plattform (LWJGL3)
│   ├── src/main/java/       # Desktop-spezifischer Code
│   │   └── StartupHelper.java
│   └── build/libs/          # Kompilierte JAR-Dateien
│
├── build.gradle             # Projektweite Gradle-Konfiguration
├── settings.gradle          # Gradle Multi-Modul-Einstellungen
├── README.md                # Projektbeschreibung
└── SPIELANLEITUNG.md        # Diese Datei
```

### 3.3 Installation und Ausführung

#### Schritt 1: Repository klonen
```bash
git clone <repository-url>
cd my-city-spiel-ws-se-project
```

#### Schritt 2: Abhängigkeiten herunterladen
```bash
./gradlew build
# Unter Windows: .\gradlew.bat build
```

#### Schritt 3: Spiel ausführen
```bash
./gradlew lwjgl3:run
# Unter Windows: .\gradlew.bat lwjgl3:run
```

Das Spiel sollte sich dann in einem neuen Fenster öffnen.

#### Schritt 4 (Optional): JAR-Datei erstellen
```bash
./gradlew lwjgl3:jar
# Die ausführbare JAR-Datei befindet sich dann unter:
# lwjgl3/build/libs/lwjgl3-1.0.jar
```

## 4. Entwicklung und Tests

### 4.1 Unit Tests ausführen

```bash
# Alle Tests ausführen
./gradlew test

# Nur ScoringTest ausführen
./gradlew test --tests "ScoringTest"

# Nur PlacementValidatorTest ausführen
./gradlew test --tests "PlacementValidatorTest"
```

Testergebnisse werden in `core/build/reports/tests/test/index.html` generiert.

### 4.2 Projekt bereinigen und neu bauen

```bash
./gradlew clean build
```

### 4.3 IntelliJ IDEA Projekt-Dateien generieren

```bash
./gradlew idea
```

Danach kann das Projekt in IntelliJ IDEA geöffnet werden.

## 5. Architekturbeschreibung

### 5.1 Kernklassen

**Board.java**
- Verwaltet das 11×11 Spielfeld
- Speichert Terrain-, Baum- und Steininformationen
- Berechnet Punkte mittels `tallyScore()`

**PlacementValidator.java**
- Validiert Platzierungsregeln
- Überprüft Grenzen, Flussberührung und -kreuzung
- Verhindert ungültige Züge

**MultiPlayerGameState.java**
- Verwaltet den Spielzustand im Mehrspielermodus
- Speichert Spielerinformation und aktuelle Rundenzustand

**Terrain.java**
- Enum mit Terraintypen: GRASS, MOUNTAIN, WATER, RIVER

### 5.2 Spielfluss

1. **Initialisierung**: Board mit zufälligen Terrainen erstellen
2. **Spieleretablierung**: Spieler werden ausgewählt (Einzelspieler oder Mehrspielermodus)
3. **Spielrunde**: 
   - Spieler wählt Position
   - PlacementValidator prüft Regelkonformität
   - Baum/Stein wird platziert
   - Punkte werden neu berechnet
4. **Spielende**: Nach X Runden wird der beste Spieler bestimmt

## 6. Multiplayer-Modus

Das Spiel unterstützt einen Mehrspielermodus, in dem mehrere Spieler nacheinander züge machen:

- **PlayerSetupScreen**: Zum Konfigurieren von Spielern
- **MultiPlayerGameScreen**: Hauptspielbildschirm
- **Player.java**: Modell für Spielerinformation (Name, Farbe, Punkte)

## 7. Häufig gestellte Fragen

**F: Kann ich das Spiel im Vollbildmodus spielen?**  
A: Ja, nutze F11 oder den entsprechenden Menüeintrag.

**F: Wie viele Spieler werden unterstützt?**  
A: Derzeit bis zu 4 Spieler im Mehrspielermodus.

**F: Kann ich meine Züge rückgängig machen?**  
A: Nein, Züge sind dauerhaft. Planen Sie strategisch!

**F: Was passiert bei einem Unentschieden (gleiche Punkte)?**  
A: Der Spieler mit mehr Bäumen gewinnt.

## 8. Fehlerbehebung

**Problem**: Spiel startet nicht  
**Lösung**: Überprüfen Sie, ob JDK 11+ installiert ist (`java -version`)

**Problem**: Gradle-Build schlägt fehl  
**Lösung**: Versuchen Sie `./gradlew clean build --refresh-dependencies`

**Problem**: Tests schlagen fehl  
**Lösung**: Überprüfen Sie die HTML-Testreporte unter `core/build/reports/tests/test/index.html`

## 9. Entwickler-Tipps

- Nutze `Board.tallyScore()` um Punkte zu berechnen
- `PlacementValidator.isValidPlacement()` validiert Züge vor der Verarbeitung
- Alle Terrainkonstanten sind in `Terrain.java` definiert
- Für neue Features: Schreibe zuerst Unit Tests (TDD-Ansatz)
