# Sensors – Project 2 (Sensory)

Mobile programming – Android, Wrocław University of Science and Technology
Author: Wojciech Grzybowski

A Jetpack Compose app that reads data from four phone sensors: the accelerometer, magnetometer, light sensor and gyroscope. Each sensor has its own screen and a different visualization drawn on a `Canvas`. The sensor list shows which of these sensors the phone has.

Screens:
1. Start – project title, short description, author
2. Sensor list – the four sensors and whether the phone has each of them
3. Accelerometer – scrolling X/Y/Z chart
4. Compass – magnetometer reading shown as a rotating compass dial
5. Light – lux meter on a logarithmic scale
6. Gyroscope – rotation speed bars with the highest value since the last reset

## Screenshots

| Start | Sensor list | Accelerometer |
|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_list.png) | ![](screenshots/3_accelerometer.png) |

| Compass | Light | Gyroscope |
|---|---|---|
| ![](screenshots/4_compass.png) | ![](screenshots/5_light.png) | ![](screenshots/6_gyroscope.png) |
