# Czujniki – Projekt 2 (Sensory)

Programowanie mobilne – Android, PWr
Autor: Wojciech Grzybowski

Aplikacja w Jetpack Compose, która czyta dane z czterech sensorów telefonu. Każdy sensor ma osobny ekran i inną wizualizację (rysowaną na `Canvas`).

Ekrany:
1. Start – tytuł projektu, autor
2. Lista czujników – czy telefon ma dany sensor
3. Akcelerometr (`TYPE_ACCELEROMETER`) – przewijany wykres osi X/Y/Z
4. Magnetometr (`TYPE_MAGNETIC_FIELD`) – kompas
5. Czujnik światła (`TYPE_LIGHT`) – miernik luksów w skali logarytmicznej
6. Żyroskop (`TYPE_GYROSCOPE`) – słupki prędkości obrotu z zapamiętanym maksimum

## Gdzie co jest w kodzie

```
sensors/SensorReader.kt      rememberSensorValues() - jedyne miejsce, gdzie czytam sensory
screens/Common.kt            wspólny wygląd ekranów: nagłówek, "brak danych", wiersz z odczytem
screens/StartScreen.kt       ekran startowy (imię, nazwisko, tytuł)
screens/SensorListScreen.kt  lista czujników - żeby dodać nowy sensor, dopisz wpis w sensorEntries
screens/AccelerometerScreen.kt   wykres (Canvas, historia 200 próbek)
screens/CompassScreen.kt     kompas (Canvas, obracana tarcza)
screens/LightScreen.kt       miernik światła (Canvas, skala logarytmiczna)
screens/GyroscopeScreen.kt   słupki (Canvas) + zapamiętane maksimum
AppNavigation.kt             trasy między ekranami
ui/theme/                    kolory i czcionki
```

Każdy ekran z sensorem wygląda tak samo:

```kotlin
val values = rememberSensorValues(Sensor.TYPE_LIGHT)   // FloatArray? z ostatnią próbką
SensorScreenLayout(title = ..., values = values, ...) { v ->
    // tu v na pewno nie jest null - rysuję odczyt
}
```

Wykres akcelerometru i maksimum żyroskopu zbierają kolejne próbki w `LaunchedEffect(values)`. Ten blok wykonuje się przy każdej nowej próbce, bo `values` to za każdym razem nowa tablica.

## Jak działa odczyt sensora

Cały odczyt jest w jednej funkcji `rememberSensorValues()` w `sensors/SensorReader.kt`:

1. `context.getSystemService(Context.SENSOR_SERVICE)` daje `SensorManager`.
2. `sensorManager.getDefaultSensor(typ)` zwraca sensor albo `null`, jeśli telefon go nie ma.
3. W `LifecycleResumeEffect` rejestruję `SensorEventListener` (`registerListener`, `SENSOR_DELAY_GAME`).
4. W `onSensorChanged` kopiuję `event.values` do stanu Compose, więc ekran sam się przerysowuje.
5. Przy `onPause` albo wyjściu z ekranu listener jest wyrejestrowany (`unregisterListener`), żeby nie zużywać baterii.

Te sensory nie wymagają żadnych uprawnień w manifeście.

Ekran jest zablokowany w pionie (`screenOrientation="portrait"`), bo kompas i wykresy liczą się względem osi telefonu.

## Testowanie na emulatorze

Extended controls → Virtual sensors, albo z terminala:

```
adb emu sensor set acceleration 0:9.81:0
adb emu sensor set magnetic-field 18:-12:-40
adb emu sensor set light 420
adb emu sensor set gyroscope 0.5:-1:2
```

## Zrzuty ekranu

| Start | Lista | Akcelerometr |
|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_lista.png) | ![](screenshots/3_akcelerometr.png) |

| Kompas | Światło | Żyroskop |
|---|---|---|
| ![](screenshots/4_kompas.png) | ![](screenshots/5_swiatlo.png) | ![](screenshots/6_zyroskop.png) |
