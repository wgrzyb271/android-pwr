# Diode – Project 3 (Network transfer)

Mobile programming – Android, Wrocław University of Science and Technology
Author: Wojciech Grzybowski

A Jetpack Compose app that sends the state of an LED through Firebase Realtime Database. One phone is the remote – it turns the LED on and off. The other is the lamp – it reads the state from the database, draws the LED on a `Canvas` and turns on the flashlight. Both screens are in the same app, so they can be opened on two phones or on a phone and an emulator.

Screens:
1. Start – project title, author
2. Menu – list of screens
3. Connection – whether the client can reach the database (`/.info/connected`), database URL, phone model
4. Remote – Turn on/Turn off button, writes to `/led`, below it the state read back from the database
5. Lamp – LED on a `Canvas` and the phone's flashlight, driven by the state in `/led`
6. History – last 20 toggles from `/history` (time, state, phone model)

## Where things are in the code

```
firebase/LedDatabase.kt      rememberLed(), rememberConnected(), rememberHistory(), setLed() - the only place that talks to the database
torch/Torch.kt               rememberTorch() - flashlight through CameraManager
screens/Common.kt            shared screen look: header, readout row, "no data" message
screens/StartScreen.kt       start screen (first name, last name, title)
screens/MenuScreen.kt        menu - to add a new screen, add an entry to menuEntries
screens/ConnectionScreen.kt  database connection state
screens/RemoteScreen.kt      remote (button + state from the database)
screens/LampScreen.kt        lamp (Canvas with the LED + flashlight)
screens/HistoryScreen.kt     list of toggles
AppNavigation.kt             routes between screens
ui/theme/                    colors and fonts
```

Screens read the database the same way:

```kotlin
val led = rememberLed()   // Led? - null until the database has sent anything
if (led == null) {
    NoDataMessage(...)
} else {
    // led.on, led.by, led.at
}
```

The remote does not keep the state on its own. The button writes `!on`, where `on` is the value read from the database, so two remotes on two phones do not get out of sync.

## How the Firebase connection works

1. In the Firebase console I created a project and a Realtime Database (region `europe-west1`), then added an Android app with the package `pl.pwr.dioda`. The downloaded `google-services.json` goes to `app/` – it is not in the repository, `app/google-services.json.template` shows its format.
2. In Gradle: the `com.google.gms.google-services` plugin (reads `google-services.json` at build time), `firebase-bom` and `firebase-database` in dependencies. The `INTERNET` permission in the manifest.
3. `Firebase.database` returns the database client with the URL taken from `google-services.json`, and `getReference("led")` – a reference to the `/led` path.
4. Reading: in `DisposableEffect` I register a `ValueEventListener` (`addValueEventListener`). `onDataChange` gets the whole node at start and after every change, and I copy it into Compose state, so the screen redraws itself. In `onDispose` the listener is removed (`removeEventListener`), so it does not run after leaving the screen.
5. Connection state: the special path `.info/connected` – the client itself writes `true`/`false` there, it is not stored in the database.
6. Writing: `setLed()` calls `setValue()` on `/led` and appends the same entry to `/history` with `push()`, which creates a new key that grows with time. The `at` field is `ServerValue.TIMESTAMP`, i.e. server time, because the clocks of two phones can differ.
7. Without internet the client queues the writes and sends them once the connection is back.

Flashlight (`torch/Torch.kt`): `CameraManager` looks for a camera with `FLASH_INFO_AVAILABLE`, and `setTorchMode()` turns it on. This method does not open the camera, so the `CAMERA` permission is not needed. After leaving the Lamp screen the flashlight is turned off.

The screen is locked in portrait (`screenOrientation="portrait"`).

## Database structure

```
/led
    on: true
    by: "sdk_gphone16k_arm64"     phone model (Build.MODEL)
    at: 1796232758000             ms since 1970, server time
/history
    -P7rn...: { on, by, at }      one entry per toggle
```

Database rules (Realtime Database → Rules) – `/led` and `/history` are public, everything else is closed:

```json
{
  "rules": {
    "led": { ".read": true, ".write": true },
    "history": { ".read": true, ".write": true }
  }
}
```

## Testing

Without a second phone the state can be changed from a terminal, and the Lamp screen updates without a restart:

```
curl -X PUT -d '{"on":true,"by":"curl","at":0}' <database-url>/led.json
curl <database-url>/led.json
```

No connection: airplane mode on the emulator – after a few seconds the Connection screen shows "no connection".

## Screenshots

| Start | Menu | Connection |
|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_menu.png) | ![](screenshots/3_connection.png) |

| Remote | Lamp | History |
|---|---|---|
| ![](screenshots/4_remote.png) | ![](screenshots/5_lamp.png) | ![](screenshots/6_history.png) |
