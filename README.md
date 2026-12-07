# Mobile programming – Android

Wrocław University of Science and Technology, winter semester 2026/27
Author: Wojciech Grzybowski

Projects for the Android course, all written in Kotlin with Jetpack Compose. Each folder is a separate Android Studio project – open the folder itself (e.g. `project2`), not the repository root.

| Folder | Project | What it does |
|---|---|---|
| [project1](project1) | Jetpack Compose | BMI calculator – 4 screens, data passed between screens |
| [project2](project2) | Sensors | accelerometer, magnetometer, light sensor and gyroscope, each with its own visualization drawn on `Canvas` |
| [project3](project3) | Network transfer | turning an LED on and off through Firebase Realtime Database – one phone is the remote, the other lights its flashlight |
| [project4](project4) | Final app | step counter + water intake counter with reminders – step sensor, 7-day history charts, WorkManager notifications |

Every project has its own README with the list of screens.

## Screenshots

### Project 1 – BMI calculator

<p>
<img src="project1/screenshots/1_start.png" width="200" alt="Start">
<img src="project1/screenshots/2_form.png" width="200" alt="Form">
<img src="project1/screenshots/3_result.png" width="200" alt="Result">
<img src="project1/screenshots/4_tips.png" width="200" alt="Tips">
</p>

### Project 2 – Sensors

<p>
<img src="project2/screenshots/1_start.png" width="200" alt="Start">
<img src="project2/screenshots/2_list.png" width="200" alt="Sensor list">
<img src="project2/screenshots/3_accelerometer.png" width="200" alt="Accelerometer">
<img src="project2/screenshots/4_compass.png" width="200" alt="Compass">
<img src="project2/screenshots/5_light.png" width="200" alt="Light">
<img src="project2/screenshots/6_gyroscope.png" width="200" alt="Gyroscope">
</p>

### Project 3 – Network transfer (Firebase)

<p>
<img src="project3/screenshots/1_start.png" width="200" alt="Start">
<img src="project3/screenshots/2_menu.png" width="200" alt="Menu">
<img src="project3/screenshots/3_connection.png" width="200" alt="Connection">
<img src="project3/screenshots/4_remote.png" width="200" alt="Remote">
<img src="project3/screenshots/5_lamp.png" width="200" alt="Lamp">
<img src="project3/screenshots/6_history.png" width="200" alt="History">
</p>

### Project 4 – Steps and water (final app)

<p>
<img src="project4/screenshots/1_start.png" width="200" alt="Start">
<img src="project4/screenshots/2_menu.png" width="200" alt="Menu">
<img src="project4/screenshots/3_steps.png" width="200" alt="Steps">
<img src="project4/screenshots/4_water.png" width="200" alt="Water">
<img src="project4/screenshots/5_history.png" width="200" alt="History">
<img src="project4/screenshots/6_settings.png" width="200" alt="Settings">
</p>

## Building

Android Studio (AGP 9, Kotlin 2.2), minSdk 24–26. Open a project folder and run the `app` configuration, or from the terminal:

```
cd project3
./gradlew installDebug
```

Project 3 needs its own Firebase config: copy `project3/app/google-services.json.template` to `project3/app/google-services.json` and fill it in, or download the file from the Firebase console (Android app `pl.pwr.dioda`). The real file is not in the repository.
