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

## Jak działa odczyt sensora

Cały odczyt jest w jednej funkcji `rememberSensorValues()` w `sensors/SensorReader.kt`:

1. `context.getSystemService(Context.SENSOR_SERVICE)` daje `SensorManager`.
2. `sensorManager.getDefaultSensor(typ)` zwraca sensor albo `null`, jeśli telefon go nie ma.
3. W `LifecycleResumeEffect` rejestruję `SensorEventListener` (`registerListener`, `SENSOR_DELAY_GAME`).
4. W `onSensorChanged` kopiuję `event.values` do stanu Compose – ekran sam się przerysowuje.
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
