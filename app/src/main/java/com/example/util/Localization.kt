package com.example.util

import com.example.data.model.FishingSafetyInfo
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.SafetyLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String, val flagEmoji: String) {
    RUSSIAN("ru", "Русский", "Русский", "🇷🇺"),
    ENGLISH("en", "English", "English", "🇬🇧"),
    GEORGIAN("ka", "Georgian", "ქართული", "🇬🇪");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: RUSSIAN
        }
    }
}

object AppLocale {

    // --- Weather Code Decoding (RU, EN, KA) ---
    fun decodeWeather(code: Int?, isDay: Boolean = true, lang: AppLanguage = AppLanguage.RUSSIAN): Pair<String, String> {
        val icon = when (code) {
            0 -> if (isDay) "sunny" else "clear_night"
            1 -> if (isDay) "mostly_sunny" else "mostly_clear_night"
            2 -> "partly_cloudy"
            3 -> "cloudy"
            45, 48 -> "fog"
            51, 53, 55 -> "drizzle"
            56, 57, 66, 67 -> "sleet"
            61, 62, 63 -> "rain"
            65 -> "rain_heavy"
            71, 73, 75, 77 -> "snow"
            80, 81 -> "rain_shower"
            82 -> "storm_rain"
            85, 86 -> "snow_storm"
            95 -> "thunderstorm"
            96, 99 -> "thunderstorm_hail"
            else -> "cloudy"
        }

        val desc = when (lang) {
            AppLanguage.RUSSIAN -> decodeWeatherRu(code)
            AppLanguage.ENGLISH -> decodeWeatherEn(code)
            AppLanguage.GEORGIAN -> decodeWeatherKa(code)
        }
        return Pair(desc, icon)
    }

    private fun decodeWeatherRu(code: Int?): String = when (code) {
        0 -> "Ясно, безоблачно"
        1 -> "Преимущественно ясно"
        2 -> "Переменная облачность"
        3 -> "Пасмурно"
        45 -> "Туман"
        48 -> "Осаждающий инейный туман"
        51 -> "Легкая морось"
        53 -> "Умеренная морось"
        55 -> "Густая морось"
        56, 57 -> "Ледяная морось"
        61 -> "Небольшой дождь"
        62 -> "Умеренный дождь"
        63 -> "Дождь"
        65 -> "Сильный проливной дождь"
        66, 67 -> "Ледяной дождь"
        71 -> "Небольшой снегопад"
        73 -> "Снегопад"
        75 -> "Сильный снегопад"
        77 -> "Снежные зерна"
        80 -> "Кратковременный легкий дождь"
        81 -> "Кратковременный ливень"
        82 -> "Шквальный ливень"
        85, 86 -> "Снегопад с метелью"
        95 -> "Гроза"
        96, 99 -> "Гроза с градом и шквалом"
        else -> "Переменные условия"
    }

    private fun decodeWeatherEn(code: Int?): String = when (code) {
        0 -> "Clear sky"
        1 -> "Mainly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45 -> "Fog"
        48 -> "Depositing rime fog"
        51 -> "Light drizzle"
        53 -> "Moderate drizzle"
        55 -> "Dense drizzle"
        56, 57 -> "Freezing drizzle"
        61 -> "Slight rain"
        62 -> "Moderate rain"
        63 -> "Rain"
        65 -> "Heavy rain"
        66, 67 -> "Freezing rain"
        71 -> "Slight snow"
        73 -> "Moderate snow"
        75 -> "Heavy snow"
        77 -> "Snow grains"
        80 -> "Light rain showers"
        81 -> "Moderate rain showers"
        82 -> "Violent rain showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Thunderstorm with heavy hail"
        else -> "Variable conditions"
    }

    private fun decodeWeatherKa(code: Int?): String = when (code) {
        0 -> "მოწმენდილი ცა"
        1 -> "ძირითადად მოწმენდილი"
        2 -> "ნაწილობრივ ღრუბლიანი"
        3 -> "მოღრუბლული"
        45 -> "ნისლი"
        48 -> "ყინულოვანი ნისლი"
        51 -> "მსუბუქი ჟინჟღლი"
        53 -> "ზომიერი ჟინჟღლი"
        55 -> "ხშირი ჟინჟღლი"
        56, 57 -> "ყინულოვანი ჟინჟღლი"
        61 -> "მცირე წვიმა"
        62 -> "ზომიერი წვიმა"
        63 -> "წვიმა"
        65 -> "ძლიერი თქეში"
        66, 67 -> "ყინულოვანი წვიმა"
        71 -> "მცირე თოვლი"
        73 -> "თოვა"
        75 -> "ძლიერი თოვა"
        77 -> "თოვლის მარცვლები"
        80 -> "ხანმოკლე მსუბუქი წვიმა"
        81 -> "ხანმოკლე თქეში"
        82 -> "შტორმული თქეში"
        85, 86 -> "ქარბუქი თოვლით"
        95 -> "ჭექა-ქუხილი"
        96, 99 -> "ჭექა-ქუხილი სეტყვით"
        else -> "ცვალებადი ამინდი"
    }

    // --- Compass Directions (RU, EN, KA) ---

    fun degreesToCompass(degrees: Double?, lang: AppLanguage = AppLanguage.RUSSIAN): String {
        if (degrees == null) return "—"
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        val idx = when {
            normalized >= 337.5 || normalized < 22.5 -> 0 // N
            normalized < 67.5 -> 1  // NE
            normalized < 112.5 -> 2 // E
            normalized < 157.5 -> 3 // SE
            normalized < 202.5 -> 4 // S
            normalized < 247.5 -> 5 // SW
            normalized < 292.5 -> 6 // W
            else -> 7               // NW
        }
        return when (lang) {
            AppLanguage.RUSSIAN -> listOf("С", "СВ", "В", "ЮВ", "Ю", "ЮЗ", "З", "СЗ")[idx]
            AppLanguage.ENGLISH -> listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[idx]
            AppLanguage.GEORGIAN -> listOf("ჩ", "ჩ-ა", "ა", "ს-ა", "ს", "ს-დ", "დ", "ჩ-დ")[idx]
        }
    }

    fun degreesToFullCompass(degrees: Double?, lang: AppLanguage = AppLanguage.RUSSIAN): String {
        if (degrees == null) return when (lang) {
            AppLanguage.RUSSIAN -> "Не определено"
            AppLanguage.ENGLISH -> "Undefined"
            AppLanguage.GEORGIAN -> "განუსაზღვრელი"
        }
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        val idx = when {
            normalized >= 337.5 || normalized < 22.5 -> 0
            normalized < 67.5 -> 1
            normalized < 112.5 -> 2
            normalized < 157.5 -> 3
            normalized < 202.5 -> 4
            normalized < 247.5 -> 5
            normalized < 292.5 -> 6
            else -> 7
        }
        return when (lang) {
            AppLanguage.RUSSIAN -> listOf(
                "Северный (С)", "Северо-Восточный (СВ)", "Восточный (В)", "Юго-Восточный (ЮВ)",
                "Южный (Ю)", "Юго-Западный (ЮЗ)", "Западный (З)", "Северо-Западный (СЗ)"
            )[idx]
            AppLanguage.ENGLISH -> listOf(
                "North (N)", "North-East (NE)", "East (E)", "South-East (SE)",
                "South (S)", "South-West (SW)", "West (W)", "North-West (NW)"
            )[idx]
            AppLanguage.GEORGIAN -> listOf(
                "ჩრდილოეთი (ჩ)", "ჩრდილო-აღმოსავლეთი (ჩ-ა)", "აღმოსავლეთი (ა)", "სამხრეთ-აღმოსავლეთი (ს-ა)",
                "სამხრეთი (ს)", "სამხრეთ-დასავლეთი (ს-დ)", "დასავლეთი (დ)", "ჩრდილო-დასავლეთი (ჩ-დ)"
            )[idx]
        }
    }

    // --- Date Formatting (RU, EN, KA) ---

    fun formatDayCardLabel(dateIso: String, dayIndex: Int, lang: AppLanguage = AppLanguage.RUSSIAN): String {
        return when (dayIndex) {
            0 -> when (lang) {
                AppLanguage.RUSSIAN -> "СЕГОДНЯ"
                AppLanguage.ENGLISH -> "TODAY"
                AppLanguage.GEORGIAN -> "დღეს"
            }
            1 -> when (lang) {
                AppLanguage.RUSSIAN -> "ЗАВТРА"
                AppLanguage.ENGLISH -> "TOMORROW"
                AppLanguage.GEORGIAN -> "ხვალ"
            }
            else -> {
                try {
                    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val date = inputFormat.parse(dateIso) ?: return dateIso
                    val locale = when (lang) {
                        AppLanguage.RUSSIAN -> Locale("ru")
                        AppLanguage.ENGLISH -> Locale.US
                        AppLanguage.GEORGIAN -> Locale("ka")
                    }
                    val outputFormat = SimpleDateFormat("d MMM", locale)
                    outputFormat.format(date).uppercase(locale)
                } catch (e: Exception) {
                    dateIso
                }
            }
        }
    }

    fun formatFullDate(dateIso: String, dayIndex: Int, lang: AppLanguage = AppLanguage.RUSSIAN): String {
        val prefix = when (dayIndex) {
            0 -> when (lang) {
                AppLanguage.RUSSIAN -> "Сегодня, "
                AppLanguage.ENGLISH -> "Today, "
                AppLanguage.GEORGIAN -> "დღეს, "
            }
            1 -> when (lang) {
                AppLanguage.RUSSIAN -> "Завтра, "
                AppLanguage.ENGLISH -> "Tomorrow, "
                AppLanguage.GEORGIAN -> "ხვალ, "
            }
            else -> ""
        }
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = inputFormat.parse(dateIso) ?: return dateIso
            val locale = when (lang) {
                AppLanguage.RUSSIAN -> Locale("ru")
                AppLanguage.ENGLISH -> Locale.US
                AppLanguage.GEORGIAN -> Locale("ka")
            }
            val outputFormat = SimpleDateFormat("d MMMM, EEEE", locale)
            prefix + outputFormat.format(date)
        } catch (e: Exception) {
            dateIso
        }
    }

    // --- Sea State and Beaufort (RU, EN, KA) ---

    fun getSeaWaveState(waveHeightMeters: Double, lang: AppLanguage = AppLanguage.RUSSIAN): String {
        return when (lang) {
            AppLanguage.RUSSIAN -> when {
                waveHeightMeters < 0.1 -> "0 баллов — Зеркальный штиль (< 0.1 м)"
                waveHeightMeters < 0.25 -> "1 балл — Спокойное море, легкая рябь (0.1–0.25 м)"
                waveHeightMeters < 0.75 -> "2 балла — Слабое волнение (0.25–0.75 м)"
                waveHeightMeters < 1.25 -> "3 балла — Легкое волнение (0.75–1.25 м)"
                waveHeightMeters < 2.0 -> "4 балла — Умеренное волнение (1.25–2.0 м)"
                waveHeightMeters < 3.5 -> "5 баллов — Бурное море (2.0–3.5 м)"
                waveHeightMeters < 6.0 -> "6 баллов — Крупное волнение (3.5–6.0 м)"
                waveHeightMeters < 8.5 -> "7 баллов — Высокое штормовое волнение (6.0–8.5 м)"
                else -> "8–9 баллов — Исключительный шторм (> 8.5 м)"
            }
            AppLanguage.ENGLISH -> when {
                waveHeightMeters < 0.1 -> "0 — Calm (glassy) (< 0.1 m)"
                waveHeightMeters < 0.25 -> "1 — Calm (rippled) (0.1–0.25 m)"
                waveHeightMeters < 0.75 -> "2 — Smooth (wavelets) (0.25–0.75 m)"
                waveHeightMeters < 1.25 -> "3 — Slight (0.75–1.25 m)"
                waveHeightMeters < 2.0 -> "4 — Moderate (1.25–2.0 m)"
                waveHeightMeters < 3.5 -> "5 — Rough (2.0–3.5 m)"
                waveHeightMeters < 6.0 -> "6 — Very rough (3.5–6.0 m)"
                waveHeightMeters < 8.5 -> "7 — High (6.0–8.5 m)"
                else -> "8–9 — Very High / Phenomenal (> 8.5 m)"
            }
            AppLanguage.GEORGIAN -> when {
                waveHeightMeters < 0.1 -> "0 ბალი — სარკისებრი სიმშვიდე (< 0.1 მ)"
                waveHeightMeters < 0.25 -> "1 ბალი — მშვიდი ზღვა, მცირე ტალღები (0.1–0.25 მ)"
                waveHeightMeters < 0.75 -> "2 ბალი — სუსტი ღელვა (0.25–0.75 მ)"
                waveHeightMeters < 1.25 -> "3 ბალი — მსუბუქი ღელვა (0.75–1.25 მ)"
                waveHeightMeters < 2.0 -> "4 ბალი — ზომიერი ღელვა (1.25–2.0 მ)"
                waveHeightMeters < 3.5 -> "5 ბალი — მძაფრი ღელვა (2.0–3.5 მ)"
                waveHeightMeters < 6.0 -> "6 ბალი — ძლიერი ღელვა (3.5–6.0 მ)"
                waveHeightMeters < 8.5 -> "7 ბალი — შტორმული ღელვა (6.0–8.5 მ)"
                else -> "8–9 ბალი — ექსტრემალური შტორმი (> 8.5 მ)"
            }
        }
    }

    fun getBeaufortText(windKmH: Double, lang: AppLanguage = AppLanguage.RUSSIAN): Pair<Int, String> {
        val scale = when {
            windKmH < 1.85 -> 0
            windKmH < 9.26 -> 1
            windKmH < 18.52 -> 2
            windKmH < 27.78 -> 3
            windKmH < 37.04 -> 4
            windKmH < 46.30 -> 5
            windKmH < 55.56 -> 6
            windKmH < 64.82 -> 7
            windKmH < 74.08 -> 8
            windKmH < 83.34 -> 9
            windKmH < 101.86 -> 10
            windKmH < 118.53 -> 11
            else -> 12
        }

        val text = when (lang) {
            AppLanguage.RUSSIAN -> when (scale) {
                0 -> "0 баллов — Штиль"
                1 -> "1 балл — Тихий бриз"
                2 -> "2 балла — Легкий бриз"
                3 -> "3 балла — Слабый ветер"
                4 -> "4 балла — Умеренный бриз"
                5 -> "5 баллов — Свежий ветер"
                6 -> "6 баллов — Сильный ветер"
                7 -> "7 баллов — Крепкий ветер"
                8 -> "8 баллов — Буря"
                9 -> "9 баллов — Шторм"
                10 -> "10 баллов — Сильный шторм"
                11 -> "11 баллов — Жестокий шторм"
                else -> "12 баллов — Ураган"
            }
            AppLanguage.ENGLISH -> when (scale) {
                0 -> "0 — Calm"
                1 -> "1 — Light air"
                2 -> "2 — Light breeze"
                3 -> "3 — Gentle breeze"
                4 -> "4 — Moderate breeze"
                5 -> "5 — Fresh breeze"
                6 -> "6 — Strong breeze"
                7 -> "7 — High wind"
                8 -> "8 — Gale"
                9 -> "9 — Strong gale"
                10 -> "10 — Storm"
                11 -> "11 — Violent storm"
                else -> "12 — Hurricane force"
            }
            AppLanguage.GEORGIAN -> when (scale) {
                0 -> "0 ბალი — სიმშვიდე"
                1 -> "1 ბალი — სუსტი ნიავი"
                2 -> "2 ბალი — მსუბუქი ნიავი"
                3 -> "3 ბალი — სუსტი ქარი"
                4 -> "4 ბალი — ზომიერი ქარი"
                5 -> "5 ბალი — ცოცხალი ქარი"
                6 -> "6 ბალი — ძლიერი ქარი"
                7 -> "7 ბალი — მაგარი ქარი"
                8 -> "8 ბალი — ძლიერი ქარიშხალი"
                9 -> "9 ბალი — შტორმი"
                10 -> "10 ბალი — ძლიერი შტორმი"
                11 -> "11 ბალი — სასტიკი შტორმი"
                else -> "12 ბალი — ქარიშხალი / ურაგანი"
            }
        }
        return Pair(scale, text)
    }

    // --- Fishing and Maritime Safety (RU, EN, KA) ---

    fun evaluateSafety(waveMeters: Double, windKmH: Double, lang: AppLanguage = AppLanguage.RUSSIAN): FishingSafetyInfo {
        return when {
            waveMeters <= 0.4 && windKmH <= 15.0 -> {
                when (lang) {
                    AppLanguage.RUSSIAN -> FishingSafetyInfo(
                        ratingTitle = "Идеальные условия",
                        safetyLevel = SafetyLevel.EXCELLENT,
                        boatRecommendationRu = "Безопасно для надувных лодок ПВХ, катеров и каяков",
                        shoreFishingRu = "Отличные условия для ловли с берега и пирсов",
                        detailedAdviceRu = "Штиль и слабый бриз способствуют активному клеву и комфортной навигации."
                    )
                    AppLanguage.ENGLISH -> FishingSafetyInfo(
                        ratingTitle = "Ideal Conditions",
                        safetyLevel = SafetyLevel.EXCELLENT,
                        boatRecommendationRu = "Safe for small boats, kayaks, and motorboats",
                        shoreFishingRu = "Excellent conditions for shore and pier fishing",
                        detailedAdviceRu = "Calm sea and gentle breeze allow smooth navigation."
                    )
                    AppLanguage.GEORGIAN -> FishingSafetyInfo(
                        ratingTitle = "იდეალური პირობები",
                        safetyLevel = SafetyLevel.EXCELLENT,
                        boatRecommendationRu = "უსაფრთხოა გასაბერი ნავებისთვის, კატერებისთვის და კაიაკებისთვის",
                        shoreFishingRu = "შესანიშნავი პირობებია ნაპირიდან და პირსიდან თევზაობისთვის",
                        detailedAdviceRu = "მშვიდი ზღვა და სუსტი ნიავი უზრუნველყოფს კომფორტულ ნავიგაციას."
                    )
                }
            }
            waveMeters <= 0.8 && windKmH <= 25.0 -> {
                when (lang) {
                    AppLanguage.RUSSIAN -> FishingSafetyInfo(
                        ratingTitle = "Благоприятные условия",
                        safetyLevel = SafetyLevel.GOOD,
                        boatRecommendationRu = "Разрешено для большинства моторных лодок и катеров",
                        shoreFishingRu = "Хорошие условия для морской рыбалки",
                        detailedAdviceRu = "Легкое волнение. Рекомендуется надеть спасательные жилеты."
                    )
                    AppLanguage.ENGLISH -> FishingSafetyInfo(
                        ratingTitle = "Favorable Conditions",
                        safetyLevel = SafetyLevel.GOOD,
                        boatRecommendationRu = "Suitable for most motorboats and vessels",
                        shoreFishingRu = "Good conditions for sea fishing",
                        detailedAdviceRu = "Slight swell. Life jackets recommended."
                    )
                    AppLanguage.GEORGIAN -> FishingSafetyInfo(
                        ratingTitle = "ხელსაყრელი პირობები",
                        safetyLevel = SafetyLevel.GOOD,
                        boatRecommendationRu = "დაშვებულია უმეტესი მოტორული ნავებისთვის და კატერებისთვის",
                        shoreFishingRu = "კარგი პირობებია საზღვაო თევზაობისთვის",
                        detailedAdviceRu = "მცირე ღელვა. რეკომენდებულია სამაშველო ჟილეტები."
                    )
                }
            }
            waveMeters <= 1.3 && windKmH <= 38.0 -> {
                when (lang) {
                    AppLanguage.RUSSIAN -> FishingSafetyInfo(
                        ratingTitle = "Умеренное волнение — Осторожно",
                        safetyLevel = SafetyLevel.MODERATE,
                        boatRecommendationRu = "Не рекомендуется для малых надувных лодок без мотора",
                        shoreFishingRu = "Ловля с берега возможна с соблюдением повышенной осторожности",
                        detailedAdviceRu = "Заметная волна и барашки. Обязательны спасжилеты и радиосвязь."
                    )
                    AppLanguage.ENGLISH -> FishingSafetyInfo(
                        ratingTitle = "Moderate Swell — Caution",
                        safetyLevel = SafetyLevel.MODERATE,
                        boatRecommendationRu = "Not recommended for small inflatable boats",
                        shoreFishingRu = "Shore fishing possible with extra caution",
                        detailedAdviceRu = "Noticeable chop and whitecaps. Life jackets mandatory."
                    )
                    AppLanguage.GEORGIAN -> FishingSafetyInfo(
                        ratingTitle = "ზომიერი ღელვა — სიფრთხილე",
                        safetyLevel = SafetyLevel.MODERATE,
                        boatRecommendationRu = "არ არის რეკომენდებული მცირე გასაბერი ნავებისთვის",
                        shoreFishingRu = "ნაპირიდან თევზაობა დასაშვებია სიფრთხილის დაცვით",
                        detailedAdviceRu = "შესამჩნევი ტალღები. სავალდებულოა სამაშველო ჟილეტები."
                    )
                }
            }
            else -> {
                when (lang) {
                    AppLanguage.RUSSIAN -> FishingSafetyInfo(
                        ratingTitle = "Штормовое предупреждение — Запрещено",
                        safetyLevel = SafetyLevel.STORM_WARNING,
                        boatRecommendationRu = "Выход в море на любых маломерных судах категорически запрещен",
                        shoreFishingRu = "Опасно находиться на пирсах, бунах и волнорезах — риск смыва волной",
                        detailedAdviceRu = "Штормовой ветер и высокие волны представляют прямую угрозу жизни."
                    )
                    AppLanguage.ENGLISH -> FishingSafetyInfo(
                        ratingTitle = "Storm Warning — Restricted",
                        safetyLevel = SafetyLevel.STORM_WARNING,
                        boatRecommendationRu = "Going to sea on small boats is strictly forbidden",
                        shoreFishingRu = "Dangerous on piers and breakwaters due to large waves",
                        detailedAdviceRu = "Gale force winds and high seas pose life hazards."
                    )
                    AppLanguage.GEORGIAN -> FishingSafetyInfo(
                        ratingTitle = "შტორმული გაფრთხილება — აკრძალულია",
                        safetyLevel = SafetyLevel.STORM_WARNING,
                        boatRecommendationRu = "ზღვაში გასვლა კატეგორიულად აკრძალულია",
                        shoreFishingRu = "სასიცოცხლოდ საშიშია პირსებსა და მოლებზე ყოფნა",
                        detailedAdviceRu = "შტორმი და ქარიშხალი პირდაპირ საფრთხეს უქმნის სიცოცხლეს."
                    )
                }
            }
        }
    }
}

typealias AppStrings = LocStrings

data class LocStrings(
    val appTitle: String,
    val appNameBadge: String,
    val mapAndWaves: String,
    val chooseLanguage: String,
    val selectLanguageSubtitle: String,
    val continueBtn: String,
    val currentPosition: String,
    val selectedLocation: String,
    val updating: String,
    val loading: String,
    val waves: String,
    val weather: String,
    val wind: String,
    val rain: String,
    val tenDayForecast: String,
    val tenDayForecastTitle: String,
    val openFullForecast: String,
    val close: String,
    val back: String,
    val waveHeight: String,
    val waveDirection: String,
    val wavePeriod: String,
    val seaState: String,
    val windSpeed: String,
    val windGusts: String,
    val windDirection: String,
    val beaufortScale: String,
    val temperature: String,
    val humidity: String,
    val pressure: String,
    val precipProb: String,
    val precipAmount: String,
    val hourlyTimeline: String,
    val maritimeSafety: String,
    val hotspots: String,
    val hotspotsTitle: String,
    val hotspotsSubtitle: String,
    val refresh: String,
    val settings: String,
    val settingsTitle: String,
    val notificationsSection: String,
    val waveAlert: String,
    val waveAlertDesc: String,
    val waveAlertThreshold: String,
    val rainAlert: String,
    val rainAlertDesc: String,
    val locationSection: String,
    val gpsCurrentLocation: String,
    val gpsLocationDesc: String,
    val selectedPointOnMap: String,
    val unitsSection: String,
    val windSpeedUnit: String,
    val apiKeySection: String,
    val language: String,
    val meters: String,
    val seconds: String,
    val noWaterData: String,
    val metersUnit: String,
    val tabSea: String,
    val tabFishing: String,
    val tabTackle: String,
    val tabAiAssistant: String,
    val tabProfile: String,
    val waveDirectionFrom: String,
    val waveDirectionBadge: String,
    val waveArrowsNotice: String,
    val allNotifications: String,
    val allNotificationsDesc: String,
    val forecast10DayToggle: String,
    val forecast10DayToggleDesc: String,
    val wave10DayAlert: String,
    val wave10DayAlertDesc: String
) {
    companion object {
        fun get(lang: AppLanguage): LocStrings = when (lang) {
            AppLanguage.RUSSIAN -> LocStrings(
                appTitle = "GeoShtorm",
                appNameBadge = "КАРТА И ВОЛНЫ",
                mapAndWaves = "КАРТА И ВОЛНЫ",
                chooseLanguage = "Выберите язык",
                selectLanguageSubtitle = "Выберите предпочтительный язык интерфейса приложения",
                continueBtn = "Продолжить",
                currentPosition = "Текущее местоположение",
                selectedLocation = "Выбранная точка",
                updating = "Обновление...",
                loading = "Обновление...",
                waves = "Волны",
                weather = "Погода",
                wind = "Ветер",
                rain = "Осадки",
                tenDayForecast = "Прогноз на 10 дней",
                tenDayForecastTitle = "ПРОГНОЗ МОРЯ И ПОГОДЫ НА 10 ДНЕЙ",
                openFullForecast = "Открыть прогноз на 10 дней",
                close = "Закрыть",
                back = "Назад",
                waveHeight = "Высота волны",
                waveDirection = "Направление волн",
                wavePeriod = "Период волн",
                seaState = "Состояние моря",
                windSpeed = "Скорость ветра",
                windGusts = "Порывы ветра",
                windDirection = "Направление ветра",
                beaufortScale = "Шкала Бофорта",
                temperature = "Температура",
                humidity = "Влажность",
                pressure = "Давление",
                precipProb = "Вероятность осадков",
                precipAmount = "Количество осадков",
                hourlyTimeline = "Почасовой прогноз",
                maritimeSafety = "Безопасность выхода в море",
                hotspots = "Акватории",
                hotspotsTitle = "Морские акватории и порты",
                hotspotsSubtitle = "Быстрый выбор ключевых прибрежных и рыболовных регионов",
                refresh = "Обновить данные",
                settings = "Настройки",
                settingsTitle = "Настройки и Уведомления",
                notificationsSection = "УВЕДОМЛЕНИЯ",
                waveAlert = "Оповещение о волнах",
                waveAlertDesc = "Оповещение за 1 день до опасного волнения на море",
                waveAlertThreshold = "Оповещать при высоте волн свыше",
                rainAlert = "Оповещение о дожде",
                rainAlertDesc = "Оповещение за 1 день до ожидаемого дождя",
                locationSection = "ИСТОЧНИК КООРДИНАТ",
                gpsCurrentLocation = "Текущее местоположение GPS",
                gpsLocationDesc = "Координаты и погода определяются автоматически по GPS устройства",
                selectedPointOnMap = "Выбранная точка на карте",
                unitsSection = "ЕДИНИЦЫ ИЗМЕРЕНИЯ",
                windSpeedUnit = "Скорость ветра",
                apiKeySection = "НАСТРОЙКА API И ДАННЫХ",
                language = "Язык приложения",
                meters = "м",
                seconds = "с",
                noWaterData = "Суша / Нет морских данных",
                metersUnit = "м",
                tabSea = "Море & Волны",
                tabFishing = "Рыбалка",
                tabTackle = "Снасти",
                tabAiAssistant = "ИИ Сканер",
                tabProfile = "Профиль",
                waveDirectionFrom = "Откуда идут волны",
                waveDirectionBadge = "Направление волн",
                waveArrowsNotice = "Стрелки на море показывают ход волны",
                allNotifications = "Все уведомления",
                allNotificationsDesc = "Главный переключатель уведомлений. Пока выключен, приложение не присылает никаких уведомлений.",
                forecast10DayToggle = "Прогноз на 10 дней",
                forecast10DayToggleDesc = "Включение или отключение прогноза на 10 дней",
                wave10DayAlert = "Оповещения о волнах на 10 дней",
                wave10DayAlertDesc = "Уведомлять о датах и высоте волн в прогнозе на 10 дней"
            )
            AppLanguage.ENGLISH -> LocStrings(
                appTitle = "GeoShtorm",
                appNameBadge = "MAP & WAVES",
                mapAndWaves = "MAP & WAVES",
                chooseLanguage = "Select Language",
                selectLanguageSubtitle = "Choose your preferred app interface language",
                continueBtn = "Continue",
                currentPosition = "Current Location",
                selectedLocation = "Selected Location",
                updating = "Updating...",
                loading = "Updating...",
                waves = "Waves",
                weather = "Weather",
                wind = "Wind",
                rain = "Rain",
                tenDayForecast = "10-Day Forecast",
                tenDayForecastTitle = "10-DAY MARINE & WEATHER FORECAST",
                openFullForecast = "Open 10-Day Forecast",
                close = "Close",
                back = "Back",
                waveHeight = "Wave Height",
                waveDirection = "Wave Direction",
                wavePeriod = "Wave Period",
                seaState = "Sea State",
                windSpeed = "Wind Speed",
                windGusts = "Wind Gusts",
                windDirection = "Wind Direction",
                beaufortScale = "Beaufort Scale",
                temperature = "Temperature",
                humidity = "Humidity",
                pressure = "Pressure",
                precipProb = "Rain Probability",
                precipAmount = "Precipitation",
                hourlyTimeline = "Hourly Forecast",
                maritimeSafety = "Maritime & Boating Safety",
                hotspots = "Hotspots",
                hotspotsTitle = "Marine Hotspots & Ports",
                hotspotsSubtitle = "Quick selection of key coastal and fishing regions",
                refresh = "Refresh data",
                settings = "Settings",
                settingsTitle = "Settings & Alerts",
                notificationsSection = "NOTIFICATIONS",
                waveAlert = "Wave Alert",
                waveAlertDesc = "1-day advance notification before dangerous wave conditions",
                waveAlertThreshold = "Alert when waves exceed",
                rainAlert = "Rain Alert",
                rainAlertDesc = "1-day advance notification before expected rainfall",
                locationSection = "LOCATION SOURCE",
                gpsCurrentLocation = "Current GPS Location",
                gpsLocationDesc = "Coordinates and weather are determined automatically via device GPS",
                selectedPointOnMap = "Selected Point on Map",
                unitsSection = "UNITS & MEASUREMENTS",
                windSpeedUnit = "Wind speed",
                apiKeySection = "API & DATA SOURCE",
                language = "App Language",
                meters = "m",
                seconds = "s",
                noWaterData = "Land / No marine data",
                metersUnit = "m",
                tabSea = "Sea & Waves",
                tabFishing = "Fishing",
                tabTackle = "Tackle",
                tabAiAssistant = "AI Scanner",
                tabProfile = "Profile",
                waveDirectionFrom = "Waves origin & path",
                waveDirectionBadge = "Wave Direction",
                waveArrowsNotice = "Arrows on sea indicate wave propagation",
                allNotifications = "All Notifications",
                allNotificationsDesc = "Master switch. When disabled, no notifications will appear.",
                forecast10DayToggle = "10-Day Forecast",
                forecast10DayToggleDesc = "Enable or disable the 10-day forecast",
                wave10DayAlert = "10-Day Wave Alerts",
                wave10DayAlertDesc = "Notify about high wave dates and heights in 10-day forecast"
            )
            AppLanguage.GEORGIAN -> LocStrings(
                appTitle = "GeoShtorm",
                appNameBadge = "რუკა & ტალღები",
                mapAndWaves = "რუკა და ტალღები",
                chooseLanguage = "აირჩიეთ ენა",
                selectLanguageSubtitle = "აირჩიეთ აპლიკაციის ინტერფეისის სასურველი ენა",
                continueBtn = "გაგრძელება",
                currentPosition = "მიმდინარე მდებარეობა",
                selectedLocation = "არჩეული წერტილი",
                updating = "განახლება...",
                loading = "განახლება...",
                waves = "ტალღები",
                weather = "ამინდი",
                wind = "ქარი",
                rain = "ნალექი",
                tenDayForecast = "10 დღიანი პროგნოზი",
                tenDayForecastTitle = "10 დღიანი საზღვაო და ამინდის პროგნოზი",
                openFullForecast = "10 დღიანი პროგნოზის გახსნა",
                close = "დახურვა",
                back = "უკან",
                waveHeight = "ტალღის სიმაღლე",
                waveDirection = "ტალღის მიმართულება",
                wavePeriod = "ტალღის პერიოდი",
                seaState = "ზღვის მდგომარეობა",
                windSpeed = "ქარის სიჩქარე",
                windGusts = "ქარის დაბერვა",
                windDirection = "ქარის მიმართულება",
                beaufortScale = "ბოფორის სკალა",
                temperature = "ტემპერატურა",
                humidity = "ტენიანობა",
                pressure = "წნევა",
                precipProb = "ნალექის ალბათობა",
                precipAmount = "ნალექის რაოდენობა",
                hourlyTimeline = "საათობრივი პროგნოზი",
                maritimeSafety = "ზღვაში გასვლის უსაფრთხოება",
                hotspots = "აკვატორიები",
                hotspotsTitle = "საზღვაო აკვატორიები და პორტები",
                hotspotsSubtitle = "სანაპირო და სათევზაო რეგიონების სწრაფი არჩევა",
                refresh = "მონაცემების განახლება",
                settings = "პარამეტრები",
                settingsTitle = "პარამეტრები და შეტყობინებები",
                notificationsSection = "შეტყობინებები",
                waveAlert = "ტალღების გაფრთხილება",
                waveAlertDesc = "შეტყობინება 1 დღით ადრე საშიში ღელვის შესახებ",
                waveAlertThreshold = "გაფრთხილება, როდესაც ტალღა აღემატება",
                rainAlert = "წვიმის გაფრთხილება",
                rainAlertDesc = "შეტყობინება 1 დღით ადრე მოსალოდნელ წვიმაზე",
                locationSection = "კოორდინატების წყარო",
                gpsCurrentLocation = "მიმდინარე GPS მდებარეობა",
                gpsLocationDesc = "კოორდინატები და ამინდი განისაზღვრება ავტომატურად GPS-ით",
                selectedPointOnMap = "რუკაზე არჩეული წერტილი",
                unitsSection = "საზომი ერთეულები",
                windSpeedUnit = "ქარის სიჩქარე",
                apiKeySection = "API კონფიგურაცია და მონაცემები",
                language = "აპლიკაციის ენა",
                meters = "მ",
                seconds = "წმ",
                noWaterData = "ხმელეთი / მონაცემი არ არის",
                metersUnit = "მ",
                tabSea = "ზღვა & ტალღები",
                tabFishing = "თევზაობა",
                tabTackle = "აღჭურვილობა",
                tabAiAssistant = "AI სკანერი",
                tabProfile = "პროფილი",
                waveDirectionFrom = "საიდან მოდის ტალღები",
                waveDirectionBadge = "ტალღის მიმართულება",
                waveArrowsNotice = "ისრები აჩვენებს ტალღის მოძრაობას",
                allNotifications = "ყველა შეტყობინება",
                allNotificationsDesc = "მთავარი ჩამრთველი. გამორთვისას არცერთი შეტყობინება არ გამოჩნდება.",
                forecast10DayToggle = "10-დღიანი პროგნოზი",
                forecast10DayToggleDesc = "10-დღიანი პროგნოზის ჩართვა ან გამორთვა",
                wave10DayAlert = "10-დღიანი ტალღების შეტყობინებები",
                wave10DayAlertDesc = "შეტყობინებები 10-დღიან პროგნოზში მაღალი ტალღების შესახებ"
            )
        }
    }
}
