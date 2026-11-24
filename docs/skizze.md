# Projektskizze: Sudoku-App für Android

## (I) Gruppe

- Projektname: Sudoku
- Teammitglieder: Marvin Stillig 3728431

## (II) Repository

- https://github.com/dasMarvin/Sudoku

// nicht betrachten
screenshots vom layout
architektur, welche repos welche view models, superbase etc
spielermanagemant, usermanagement

user-friendly und perfermance raus
"backend fertig" viel zu unkonkret
// bis hier

## (1) Thema, Kontext und Idee

Die App ermöglicht es, Sudokus auf einem Android-Gerät zu spielen. Geplant sind Spielfelder in den Größen 6x6, 9x9 und 16x16 sowie verschiedene Schwierigkeitsgrade.

Für jedes Spiel werden Daten wie die Lösedauer und die Anzahl gelöster Sudokus erfasst. Die persönlichen Statistiken stehen in der App zur Verfügung und ermöglichen einen Vergleich mit früheren Spielen.

Bei der Daily Challenge erhalten alle Spieler für einen Tag dasselbe Sudoku. Auch die Rätsel vergangener Tage sollen spielbar sein. Die eigene Lösedauer kann mit der durchschnittlichen Lösedauer aller Teilnehmer für das jeweilige Rätsel verglichen werden; das eigene Ergebnis zählt nach der Übertragung ebenfalls dazu.

## (2) Anwendungsfälle und Anforderungen

### Anwendungsfälle

1. Ein Sudoku in einer gewählten Größe und Schwierigkeit spielen.
2. Die Daily Challenge für den aktuellen Tag oder einen vergangenen Tag spielen.
3. Ein unterbrochenes Spiel fortsetzen.
4. Persönliche Statistiken und die Durchschnittszeit einer Daily Challenge einsehen.

### Funktionale Anforderungen

1. Sudokus können ausgefüllt und auf eine korrekte Lösung geprüft werden.
2. Eigene Spieldaten werden erfasst und nach Größe und Schwierigkeit ausgewertet.
3. Ein unvollendetes Spiel wird mit Eingaben, Notizen und vergangener Spielzeit gespeichert. Bei geschlossener App läuft die Spielzeit nicht weiter.
4. Während des Spiels können Notizen in Zellen eingetragen werden. Hinweise sind optional.
5. Für jede Daily Challenge werden die eigene Zeit und, falls Ergebnisse vorliegen, die durchschnittliche Lösedauer angezeigt.
6. Reguläre Spiele und bereits gespeicherte Spielstände können ohne Internetverbindung genutzt werden. Das erstmalige Laden einer Daily Challenge und der Abruf der aktuellen Durchschnittszeit benötigen eine Verbindung. Ergebnisse werden bei fehlender Verbindung lokal vorgemerkt und später erneut übertragen.

### Nicht-funktionale Anforderungen

1. Persönliche Spielstände und Statistiken werden lokal gespeichert. Für den Vergleich werden nur die benötigten Daily-Challenge-Ergebnisse an das Backend übertragen.
2. Andere Spieler dürfen keine einzelnen Ergebnisse abrufen; der Vergleich erfolgt über zusammengefasste Werte.
3. Als Leistungsziel soll die Erzeugung eines 9x9-Sudokus auf dem Entwicklungsgerät höchstens eine Sekunde dauern. Dies wird anhand mehrerer Erzeugungen überprüft.

## (3) Konzept und geplanter Aufbau

### Bildschirme

- **Home:** Navigation zu einem neuen Spiel, zur Daily Challenge, zu Statistiken und Einstellungen sowie zum Fortsetzen eines gespeicherten Spiels.
- **Neues Spiel:** Auswahl der Größe und des Schwierigkeitsgrades.
- **Spiel:** Oben stehen Informationen wie die Zeit, darunter das Sudoku-Spielfeld. Über eine Zahlenleiste wird ein Wert in die ausgewählte Zelle eingetragen; weitere Aktionen sind Notizen und das Prüfen der Lösung.
- **Daily Challenge:** Ein Kalender ermöglicht die Auswahl eines Tages. Dazu werden Informationen zum Rätsel, die eigene Zeit und die durchschnittliche Lösedauer angezeigt.
- **Statistiken:** Anzeige eigener Spielzahlen und Lösedauern, beispielsweise nach Größe und Schwierigkeit.

### UI-Vorlagen

Die Gestaltung der Benutzeroberfläche orientiert sich am Aufbau gängiger Sudoku-Apps. Die folgenden Screenshots dienen als Vorlage für die Anordnung des Spielfelds mit Zahlenleiste und für die Datumsauswahl der Daily Challenge:

| Spielbildschirm | Daily Challenge |
|---|---|
| ![Beispiel eines Sudoku-Spielbildschirms mit Spielfeld und Zahlenleiste](sudoku_solve.PNG) | ![Beispiel einer Daily Challenge mit Kalender zur Datumsauswahl](daily_challange.PNG) |

### Architektur

Die App wird in Kotlin mit Jetpack Compose entwickelt. Geplant ist eine MVVM-Architektur: Die Oberfläche zeigt den Zustand eines ViewModels an und leitet Benutzeraktionen an dieses weiter. Die ViewModels greifen über Repositories auf lokale und entfernte Datenquellen zu. Die folgende Aufteilung beschreibt die Planung; die Komponenten sind noch nicht alle implementiert.

| Repository | Aufgabe | Geplante Datenquelle |
|---|---|---|
| `PuzzleRepository` | Sudokus für die gewählte Größe und Schwierigkeit bereitstellen; Generator und Lösungsprüfung nutzen | Lokale Sudoku-Logik |
| `GameRepository` | Spielstände, Eingaben, Notizen und Spielzeiten speichern und laden | Lokale Room-Datenbank |
| `StatisticsRepository` | Persönliche Spielergebnisse speichern und für Statistiken auswerten | Lokale Room-Datenbank |
| `DailyChallengeRepository` | Tagesrätsel und Durchschnittszeiten laden sowie Ergebnisse übertragen | Supabase; lokale Speicherung für ausstehende Ergebnisse |
| `UserRepository` | Anonyme Identität und Sitzung verwalten | Supabase Auth |

| ViewModel | Verantwortung |
|---|---|
| `HomeViewModel` | Zustand für den Home-Bildschirm und verfügbare gespeicherte Spiele |
| `NewGameViewModel` | Auswahl von Größe und Schwierigkeit und Start eines neuen Spiels |
| `GameViewModel` | Spielfeldzustand, Eingaben, Notizen, Zeit und Lösungsprüfung |
| `DailyChallengeViewModel` | Datumsauswahl, Tagesrätsel, eigene Zeit und Durchschnittszeit |
| `StatisticsViewModel` | Aufbereitung der persönlichen Statistiken |
| `SettingsViewModel` | Zustand und Änderungen der Einstellungen |

### Backend und Usermanagement

Als kleines Backend ist **Supabase** mit PostgreSQL, Supabase Auth und der Kotlin-Bibliothek `supabase-kt` geplant. Ein eigener Server ist nicht vorgesehen. Eine Tabelle für Tagesrätsel ordnet jedem Datum ein Sudoku zu. Eine Ergebnistabelle speichert die anonyme User-ID, das Datum des Rätsels und die benötigte Zeit in Sekunden.

Es gibt vorerst weder eine klassische Registrierung noch einen Login. Bei bestehender Internetverbindung meldet die App den Spieler im Hintergrund anonym bei Supabase an und speichert die Sitzung für spätere Aufrufe. Die dabei vergebene User-ID ordnet die Daily-Challenge-Ergebnisse zu; eine E-Mail-Adresse oder ein Passwort ist nicht erforderlich.

Pro anonymer User-ID und Rätseldatum wird höchstens ein Ergebnis berücksichtigt: die Zeit des ersten abgeschlossenen Versuchs. Eine eindeutige Datenbankregel verhindert doppelte Einträge, auch wenn eine Übertragung wiederholt wird. Eine Datenbankfunktion stellt die durchschnittliche Lösedauer bereit; falls noch keine Ergebnisse vorhanden sind, zeigt die App einen entsprechenden Hinweis statt einer Durchschnittszeit an.

Row Level Security begrenzt das Einfügen und Lesen individueller Ergebnisse auf die jeweils eigene User-ID. Andere Spieler erhalten nur zusammengefasste Werte. Die anonyme Identität beweist allerdings weder, dass es sich um eine bestimmte Person handelt, noch, dass eine übermittelte Zeit unverfälscht ist. Geht die gespeicherte Sitzung verloren, etwa nach dem Löschen der App-Daten oder einer Neuinstallation ohne Wiederherstellung, entsteht eine neue ID. Dieselbe Person kann dann erneut zum Durchschnitt beitragen.

## (4) Arbeitspakete und Aufteilung

Ich werde alles alleine machen. Die Arbeit umfasst die Sudoku-Logik, die Android-Oberfläche, die lokale Speicherung, die Einrichtung und Anbindung von Supabase sowie Tests und Dokumentation.

## (5) Meilensteine

| Termin | Überprüfbares Ergebnis |
|---|---|
| 24.11.26 | Datenmodelle `Sudoku`, `Cell` und `SudokuType` sowie Tests sind angelegt; ein Beispiel-Sudoku wird angezeigt. |
| 30.11.26 | Erzeugung und Lösungsprüfung für 9x9-Sudokus sind implementiert und mit Tests überprüft. |
| 06.12.26 | Erzeugung und Lösungsprüfung unterstützen auch 6x6 und 16x16 sowie die vorgesehenen Schwierigkeitsgrade; Tests prüfen die erzeugten Rätsel. |
| 13.12.26 | Der Spielbildschirm unterstützt Auswahl, Eingabe, Notizen, Timer und Lösungsprüfung; ein neues Spiel lässt sich starten und abschließen. |
| 20.12.26 | Room speichert Spielstände und persönliche Ergebnisse; ein Spiel lässt sich nach einem App-Neustart fortsetzen und Statistiken werden angezeigt. |
| 27.12.26 | Supabase enthält Tagesrätsel und Ergebnisse; anonyme Anmeldung, Zugriffsregeln, Ergebnisübertragung und Durchschnittsberechnung sind eingerichtet und überprüft. |
| 03.01.27 | Die Daily Challenge mit Datumsauswahl, eigenem Ergebnis und Durchschnitt ist in die App integriert; ausstehende Ergebnisse werden erneut übertragen. Home und Einstellungen sind erreichbar. |
| 10.01.27 | Geplante Anwendungsfälle und Zugriffsregeln sind getestet, Fehler behoben und die Dokumentation vorbereitet; verbleibende Zeit dient als Puffer. |
| 14.01.27 | Abgabe und Vorstellung. |

## (6) Ausblick

Nach dem Mindestumfang könnten Hinweise, eine optionale Verknüpfung der anonymen Identität mit einem Konto oder weitere Rätsel- und Logikspiele ergänzt werden. Diese Funktionen gehören nur, falls zeitlich möglich, zum geplanten Abgabeumfang.
