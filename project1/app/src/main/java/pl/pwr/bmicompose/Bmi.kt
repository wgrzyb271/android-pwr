package pl.pwr.bmicompose

import androidx.compose.ui.graphics.Color

/** Kategorie BMI wg WHO wraz z kolorem i poradami. */
enum class BmiCategory(val label: String, val color: Color, val tips: List<String>) {
    UNDERWEIGHT(
        "Niedowaga", Color(0xFF2196F3),
        listOf(
            "Jedz regularnie 5 posiłków dziennie.",
            "Wybieraj produkty bogate w białko i zdrowe tłuszcze.",
            "Dodaj trening siłowy, aby budować masę mięśniową.",
            "Skonsultuj się z dietetykiem."
        )
    ),
    NORMAL(
        "Waga prawidłowa", Color(0xFF4CAF50),
        listOf(
            "Utrzymuj obecne nawyki żywieniowe.",
            "Ruszaj się min. 150 minut tygodniowo.",
            "Pij ok. 2 litry wody dziennie.",
            "Dbaj o 7–8 godzin snu."
        )
    ),
    OVERWEIGHT(
        "Nadwaga", Color(0xFFFF9800),
        listOf(
            "Ogranicz słodycze i słodzone napoje.",
            "Codziennie spaceruj min. 30 minut.",
            "Jedz więcej warzyw i produktów pełnoziarnistych.",
            "Kontroluj wielkość porcji."
        )
    ),
    OBESITY(
        "Otyłość", Color(0xFFF44336),
        listOf(
            "Skonsultuj się z lekarzem lub dietetykiem.",
            "Wprowadzaj zmiany stopniowo – małymi krokami.",
            "Wybierz aktywność o niskim obciążeniu stawów (pływanie, rower).",
            "Prowadź dzienniczek posiłków."
        )
    );

    companion object {
        fun from(bmi: Float): BmiCategory = when {
            bmi < 18.5f -> UNDERWEIGHT
            bmi < 25f -> NORMAL
            bmi < 30f -> OVERWEIGHT
            else -> OBESITY
        }
    }
}

/** BMI = masa [kg] / (wzrost [m])^2 */
fun calculateBmi(heightCm: Int, weightKg: Int): Float {
    val heightM = heightCm / 100f
    return weightKg / (heightM * heightM)
}
