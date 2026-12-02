# Sensors – Project 2 (Sensory)

Mobile programming – Android, Wrocław University of Science and Technology
Author: Wojciech Grzybowski

A Jetpack Compose app that reads data from four phone sensors. Each sensor has its own screen and a different visualization (drawn on a `Canvas`).

Screens:
1. Start – project title, author
2. Sensor list – whether the phone has a given sensor
3. Accelerometer (`TYPE_ACCELEROMETER`) – scrolling X/Y/Z chart
4. Magnetometer (`TYPE_MAGNETIC_FIELD`) – compass
5. Light sensor (`TYPE_LIGHT`) – lux meter on a logarithmic scale
6. Gyroscope (`TYPE_GYROSCOPE`) – rotation speed bars with a remembered peak

## Where things are in the code

```
sensors/SensorReader.kt      rememberSensorValues() - the only place that reads sensors
screens/Common.kt            shared screen look: header, "no data", readout row
screens/StartScreen.kt       start screen (first name, last name, title)
screens/SensorListScreen.kt  sensor list - to add a new sensor, add an entry to sensorEntries
screens/AccelerometerScreen.kt   chart (Canvas, history of 200 samples)
screens/CompassScreen.kt     compass (Canvas, rotating dial)
screens/LightScreen.kt       light meter (Canvas, logarithmic scale)
screens/GyroscopeScreen.kt   bars (Canvas) + remembered peak
AppNavigation.kt             routes between screens
ui/theme/                    colors and fonts
```

Every sensor screen looks the same:

```kotlin
val values = rememberSensorValues(Sensor.TYPE_LIGHT)   // FloatArray? with the latest sample
SensorScreenLayout(title = ..., values = values, ...) { v ->
    // here v is never null - draw the reading
}
```

The accelerometer chart and the gyroscope peak collect samples in `LaunchedEffect(values)`. This block runs on every new sample, because `values` is a new array each time.

## How sensor reading works

All reading happens in one function, `rememberSensorValues()` in `sensors/SensorReader.kt`:

1. `context.getSystemService(Context.SENSOR_SERVICE)` gives a `SensorManager`.
2. `sensorManager.getDefaultSensor(type)` returns the sensor, or `null` if the phone doesn't have it.
3. In `LifecycleResumeEffect` I register a `SensorEventListener` (`registerListener`, `SENSOR_DELAY_GAME`).
4. In `onSensorChanged` I copy `event.values` into Compose state, so the screen redraws itself.
5. On `onPause` or when leaving the screen the listener is unregistered (`unregisterListener`) to save battery.

These sensors don't need any permissions in the manifest.

The screen is locked to portrait (`screenOrientation="portrait"`), because the compass and charts are calculated relative to the phone's axes.

## Testing on the emulator

Extended controls → Virtual sensors, or from the terminal:

```
adb emu sensor set acceleration 0:9.81:0
adb emu sensor set magnetic-field 18:-12:-40
adb emu sensor set light 420
adb emu sensor set gyroscope 0.5:-1:2
```

## Screenshots

| Start | List | Accelerometer |
|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_lista.png) | ![](screenshots/3_akcelerometr.png) |

| Compass | Light | Gyroscope |
|---|---|---|
| ![](screenshots/4_kompas.png) | ![](screenshots/5_swiatlo.png) | ![](screenshots/6_zyroskop.png) |
