# Dioda – Projekt 3 (Transfer przez sieć)

Programowanie mobilne – Android, PWr
Autor: Wojciech Grzybowski

Aplikacja w Jetpack Compose, która przesyła stan diody przez Firebase Realtime Database. Jeden telefon jest pilotem – zapala i gasi diodę. Drugi jest lampą – czyta stan z bazy, rysuje diodę na `Canvas` i włącza latarkę. Oba ekrany są w tej samej aplikacji, więc można je otworzyć na dwóch telefonach albo na telefonie i emulatorze.

Ekrany:
1. Start – tytuł projektu, autor
2. Menu – lista ekranów
3. Połączenie – czy klient widzi bazę (`/.info/connected`), adres bazy, model telefonu
4. Pilot – przycisk Włącz/Wyłącz, zapis do `/led`, pod spodem stan odczytany z powrotem z bazy
5. Lampa – dioda na `Canvas` i latarka telefonu, sterowane stanem z `/led`
6. Historia – ostatnie 20 przełączeń z `/history` (godzina, stan, model telefonu)

## Gdzie co jest w kodzie

```
firebase/LedDatabase.kt      rememberLed(), rememberConnected(), rememberHistory(), setLed() - jedyne miejsce, gdzie łączę się z bazą
torch/Torch.kt               rememberTorch() - latarka przez CameraManager
screens/Common.kt            wspólny wygląd ekranów: nagłówek, wiersz z odczytem, komunikat "brak danych"
screens/StartScreen.kt       ekran startowy (imię, nazwisko, tytuł)
screens/MenuScreen.kt        menu - żeby dodać nowy ekran, dopisz wpis w menuEntries
screens/ConnectionScreen.kt  stan połączenia z bazą
screens/RemoteScreen.kt      pilot (przycisk + stan z bazy)
screens/LampScreen.kt        lampa (Canvas z diodą + latarka)
screens/HistoryScreen.kt     lista przełączeń
AppNavigation.kt             trasy między ekranami
ui/theme/                    kolory i czcionki
```

Ekrany czytają bazę tak samo:

```kotlin
val led = rememberLed()   // Led? - null, dopóki baza nic nie przysłała
if (led == null) {
    NoDataMessage(...)
} else {
    // led.on, led.by, led.at
}
```

Pilot nie pamięta stanu u siebie. Przycisk zapisuje `!on`, gdzie `on` to wartość odczytana z bazy, więc dwa piloty na dwóch telefonach nie rozjadą się ze sobą.

## Jak działa połączenie z Firebase

1. W konsoli Firebase utworzyłem projekt i bazę Realtime Database (region `europe-west1`), potem dodałem aplikację Android z pakietem `pl.pwr.dioda`. Pobrany plik `google-services.json` leży w `app/`.
2. W Gradle: plugin `com.google.gms.google-services` (czyta `google-services.json` przy budowaniu), `firebase-bom` i `firebase-database` w zależnościach. W manifeście uprawnienie `INTERNET`.
3. `Firebase.database` zwraca klienta bazy z adresem wziętym z `google-services.json`, a `getReference("led")` – odnośnik do ścieżki `/led`.
4. Odczyt: w `DisposableEffect` rejestruję `ValueEventListener` (`addValueEventListener`). `onDataChange` dostaje cały węzeł przy starcie i po każdej zmianie, a ja kopiuję go do stanu Compose, więc ekran sam się przerysowuje. W `onDispose` listener jest usuwany (`removeEventListener`), żeby nie działał po wyjściu z ekranu.
5. Stan połączenia: specjalna ścieżka `.info/connected` – klient sam wpisuje tam `true`/`false`, nie leży ona w bazie.
6. Zapis: `setLed()` robi `setValue()` na `/led` i ten sam wpis dopisuje do `/history` przez `push()`, który tworzy nowy klucz rosnący z czasem. Pole `at` to `ServerValue.TIMESTAMP`, czyli czas serwera, bo zegary dwóch telefonów mogą się różnić.
7. Bez internetu klient trzyma zapisy w kolejce i wysyła je po powrocie połączenia.

Latarka (`torch/Torch.kt`): `CameraManager` szuka aparatu z `FLASH_INFO_AVAILABLE`, a `setTorchMode()` ją włącza. Ta metoda nie otwiera aparatu, więc nie trzeba uprawnienia `CAMERA`. Po wyjściu z ekranu Lampa latarka jest gaszona.

Ekran jest zablokowany w pionie (`screenOrientation="portrait"`).

## Struktura bazy

```
/led
    on: true
    by: "sdk_gphone16k_arm64"     model telefonu (Build.MODEL)
    at: 1796232758000             ms od 1970, czas serwera
/history
    -P7rn...: { on, by, at }      jeden wpis na każde przełączenie
```

Reguły bazy (Realtime Database → Rules) – `/led` i `/history` są publiczne, reszta zamknięta:

```json
{
  "rules": {
    "led": { ".read": true, ".write": true },
    "history": { ".read": true, ".write": true }
  }
}
```

## Testowanie

Bez drugiego telefonu stan można zmienić z terminala, a ekran Lampa zmieni się bez restartu:

```
curl -X PUT -d '{"on":true,"by":"curl","at":0}' <database-url>/led.json
curl <database-url>/led.json
```

Brak połączenia: tryb samolotowy na emulatorze – ekran Połączenie po kilku sekundach pokazuje „brak połączenia”.

## Zrzuty ekranu

| Start | Menu | Połączenie |
|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_menu.png) | ![](screenshots/3_polaczenie.png) |

| Pilot | Lampa | Historia |
|---|---|---|
| ![](screenshots/4_pilot.png) | ![](screenshots/5_lampa.png) | ![](screenshots/6_historia.png) |
