package pl.pwr.bmicompose

import androidx.compose.ui.graphics.Color

fun calculateBmi(heightCm: Int, weightKg: Int): Float {
    val heightM = heightCm / 100f
    // liczymy bmi
    return weightKg / (heightM * heightM)
}

fun bmiCategory(bmi: Float): String = when {
    bmi < 18.5f -> "Niedowaga"
    bmi < 25f -> "Waga prawidłowa"
    bmi < 30f -> "Nadwaga"
    else -> "Otyłość"
}

fun bmiColor(bmi: Float): Color = when {
    bmi < 18.5f -> Color(0xFF2196F3)
    bmi < 25f -> Color(0xFF4CAF50)
    bmi < 30f -> Color(0xFFFF9800)
    else -> Color(0xFFF44336)
}

fun bmiTips(bmi: Float): List<String> = when {
    bmi < 18.5f -> listOf(
        "Jedz regularnie 5 posiłków dziennie.",
        "Wybieraj produkty bogate w białko i zdrowe tłuszcze.",
        "Dodaj trening siłowy, aby budować masę mięśniową.",
        "Skonsultuj się z dietetykiem."
    )
    bmi < 25f -> listOf(
        "Utrzymuj obecne nawyki żywieniowe.",
        "Ruszaj się min. 150 minut tygodniowo.",
        "Pij ok. 2 litry wody dziennie.",
        "Dbaj o 7–8 godzin snu."
    )
    bmi < 30f -> listOf(
        "Ogranicz słodycze i słodzone napoje.",
        "Codziennie spaceruj min. 30 minut.",
        "Jedz więcej warzyw i produktów pełnoziarnistych.",
        "Kontroluj wielkość porcji."
    )
    else -> listOf(
        "Skonsultuj się z lekarzem lub dietetykiem.",
        "Wprowadzaj zmiany stopniowo – małymi krokami.",
        "Wybierz aktywność o niskim obciążeniu stawów (pływanie, rower).",
        "Prowadź dzienniczek posiłków."
    )
}
