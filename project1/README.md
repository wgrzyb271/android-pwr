# Kalkulator BMI – Projekt 1 (Jetpack Compose)

Programowanie mobilne – Android, PWr
Autor: Wojciech Grzybowski

Prosta aplikacja w Jetpack Compose, która liczy BMI.

Ekrany:
1. Start – tytuł projektu, autor, przycisk "Rozpocznij"
2. Formularz – imię, wzrost i waga (przyciski - / +), przycisk "Oblicz BMI"
3. Wynik – BMI i kategoria
4. Porady – lista porad do odhaczenia

Dane między ekranami są przekazywane przez argumenty w nawigacji (Navigation Compose):
- formularz -> wynik: imię, wzrost, waga
- wynik -> porady: imię, bmi

## Zrzuty ekranu

| Start | Formularz | Wynik | Porady |
|---|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_formularz.png) | ![](screenshots/3_wynik.png) | ![](screenshots/4_porady.png) |
