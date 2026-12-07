# Diode – Project 3 (Network transfer)

Mobile programming – Android, Wrocław University of Science and Technology
Author: Wojciech Grzybowski

A Jetpack Compose app that sends the state of an LED through Firebase Realtime Database. One phone is the remote – it turns the LED on and off. The other is the lamp – it reads the state from the database, draws the LED on a `Canvas` and turns on the phone's flashlight. Both screens are in the same app, so they can be opened on two phones or on a phone and an emulator.

Screens:
1. Start – project title, short description, author
2. Menu – list of screens
3. Connection – whether the app can reach the database, database URL, phone model
4. Remote – Turn on/Turn off button and the LED state read back from the database
5. Lamp – the LED on a `Canvas` and the phone's flashlight, driven by the state in the database
6. History – last 20 toggles (time, state, phone model)

## Screenshots

| Start | Menu | Connection |
|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_menu.png) | ![](screenshots/3_connection.png) |

| Remote | Lamp | History |
|---|---|---|
| ![](screenshots/4_remote.png) | ![](screenshots/5_lamp.png) | ![](screenshots/6_history.png) |
