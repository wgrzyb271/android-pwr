# Projekt 1: Jetpack Compose – Kalkulator BMI

Programowanie mobilne – Android, Politechnika Wrocławska.

Aplikacja napisana w całości w **Jetpack Compose** (Kotlin, Material 3, Navigation Compose).

## Ekrany

| # | Ekran | Co robi |
|---|-------|---------|
| 1 | `StartScreen` | Ekran startowy: tytuł projektu, imię i nazwisko autora, opis. Przycisk „Rozpocznij”. |
| 2 | `FormScreen` | Formularz: imię użytkownika, wzrost i waga (suwaki + przyciski −/+). Walidacja i przycisk „Oblicz BMI”. |
| 3 | `ResultScreen` | Odbiera imię, wzrost i wagę, liczy BMI, pokazuje kategorię i animowaną kolorową skalę (Canvas). |
| 4 | `TipsScreen` | Odbiera imię i BMI, wyświetla porady dla kategorii; porady można odhaczać kliknięciem. |

## Wymagania z zajęć

- **3.0** – Jetpack Compose + reakcja na przyciski (walidacja formularza, −/+, suwaki, odhaczanie porad).
- **4.0** – 4 różne ekrany (`screens/`).
- **5.0** – przekazywanie danych między ekranami: argumenty tras w `NavHost`
  (`result/{name}/{height}/{weight}` → `tips/{name}/{bmi}`), zob. `AppNavigation.kt`.

## Struktura

```
app/src/main/java/pl/pwr/bmicompose/
├── MainActivity.kt      – setContent { AppNavigation() }
├── AppNavigation.kt     – NavHost, trasy i argumenty
├── Bmi.kt               – obliczanie BMI + kategorie (enum)
├── screens/             – 4 ekrany (@Composable)
└── ui/theme/Theme.kt    – motyw Material 3
```

## Uruchomienie

Otwórz folder w Android Studio i uruchom konfigurację `app`, albo:

```
./gradlew installDebug
```

## Zrzuty ekranu

| Start | Formularz | Wynik | Porady |
|---|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_formularz.png) | ![](screenshots/3_wynik.png) | ![](screenshots/4_porady.png) |
