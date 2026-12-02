# BMI Calculator – Project 1 (Jetpack Compose)

Mobile programming – Android, Wrocław University of Science and Technology
Author: Wojciech Grzybowski

A simple Jetpack Compose app that calculates BMI.

Screens:
1. Start – project title, author, "Start" button
2. Form – name, height and weight (sliders), "Calculate BMI" button
3. Result – BMI and category
4. Tips – a list of tips to check off

Data is passed between screens as navigation arguments (Navigation Compose):
- form -> result: name, height, weight
- result -> tips: name, bmi

## Screenshots

| Start | Form | Result | Tips |
|---|---|---|---|
| ![](screenshots/1_start.png) | ![](screenshots/2_formularz.png) | ![](screenshots/3_wynik.png) | ![](screenshots/4_porady.png) |
