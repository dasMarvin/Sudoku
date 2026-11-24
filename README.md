# Sudoku

## Datenmodell

`SudokuType` beschreibt Spielfeldgröße und Blockabmessungen; `STANDARD_9X9`
ist die vorgesehene Variante für den Einstieg. `Sudoku` enthält ein vollständig
gelöstes Spielfeld aus `Cell`-Objekten. Jede Zelle speichert ihren Lösungswert
in `value`, ob er vorgegeben war, den optionalen Spielerwert `enteredValue`
und mögliche Notizen. Der Spielerwert darf auch falsch sein; `null` bedeutet,
dass noch kein Wert eingetragen ist. Vorgegebene Zellen haben keinen
Spielerwert.

Für die Anzeige liefert `Cell.displayValue` den vorgegebenen Wert oder die
Spielereingabe; bei einer leeren Zelle ist das Ergebnis `null`. `Cell.isSolved`
ist nur dann wahr, wenn der Spielerwert mit der Lösung übereinstimmt. So bleibt
eine falsche Eingabe sichtbar, ohne als gelöst zu gelten.

Das Modell prüft Maße, Wertebereiche und die Sudoku-Regeln für die hinterlegte
Lösung. `Sudoku.isSolved` ist erst wahr, wenn alle Zellen vorgegeben oder
richtig ausgefüllt sind. Der Zugriff über `sudoku[zeile, spalte]`, `row`,
`column` und `block` verwendet nullbasierte Indizes; `block` liefert den Block,
der die angegebene Zelle enthält.

Das Spielfeld und die Notizen verwenden unveränderliche Kotlin-Collections
(`kotlinx.collections.immutable`). Änderungen erzeugen mit `copy` und den
Collection-Methoden wie `set`, `add` oder `remove` neue Objekte. Aktuell
erstellt das Modell keine Rätsel.

## Beispiel-Sudoku

Für Tests und die spätere UI steht ein festes 9×9-Sudoku mit 32 Vorgaben unter
`SampleSudokus.standard9x9` bereit:

```kotlin
import com.example.sudoku.data.sample.SampleSudokus

val sudoku = SampleSudokus.standard9x9
```

Es enthält die vollständige Lösung, beginnt ohne Spielereingaben und hat genau
eine Lösung. Die App zeigt es beim Start an; Eingaben sind in der Ansicht noch
nicht möglich.
