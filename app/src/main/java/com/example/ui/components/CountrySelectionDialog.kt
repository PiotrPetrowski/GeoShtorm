package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

data class WorldCountryItem(
    val code: String,
    val flag: String,
    val nameRu: String,
    val nameEn: String,
    val defaultLat: Double,
    val defaultLon: Double,
    val defaultZoom: Double = 9.0,
    val cities: List<WorldCityItem>
)

data class WorldCityItem(
    val nameRu: String,
    val nameEn: String,
    val regionRu: String,
    val latitude: Double,
    val longitude: Double,
    val isCoastal: Boolean = true,
    val zoomLevel: Double = 11.0
)

object WorldCountriesDirectory {
    val COUNTRIES = listOf(
        WorldCountryItem(
            code = "GE",
            flag = "🇬🇪",
            nameRu = "Грузия",
            nameEn = "Georgia",
            defaultLat = 41.6428,
            defaultLon = 41.6339,
            defaultZoom = 10.0,
            cities = listOf(
                WorldCityItem("Батуми", "Batumi", "Аджария (Побережье)", 41.6428, 41.6339, true, 12.0),
                WorldCityItem("Кобулети", "Kobuleti", "Аджария (Курорт)", 41.8214, 41.7753, true, 12.0),
                WorldCityItem("Поти", "Poti", "Самегрело (Морской порт)", 42.1462, 41.6720, true, 12.0),
                WorldCityItem("Сарпи", "Sarpi", "Аджария (Граница)", 41.5217, 41.5528, true, 13.0),
                WorldCityItem("Чакви", "Chakvi", "Аджария (Побережье)", 41.7225, 41.7314, true, 12.5),
                WorldCityItem("Уреки", "Ureki", "Гурия (Магнитные пески)", 41.9867, 41.7583, true, 12.5),
                WorldCityItem("Шекветили", "Shekvetili", "Гурия (Курорт)", 41.9214, 41.7658, true, 12.5),
                WorldCityItem("Анаклия", "Anaklia", "Самегрело (Побережье)", 42.3925, 41.5683, true, 12.0),
                WorldCityItem("Тбилиси", "Tbilisi", "Столица", 41.7151, 44.8271, false, 11.5),
                WorldCityItem("Кутаиси", "Kutaisi", "Имерети", 42.2679, 42.6946, false, 11.5),
                WorldCityItem("Гудаури", "Gudauri", "Мцхета-Мтианети (Горы)", 42.4781, 44.4756, false, 12.0)
            )
        ),
        WorldCountryItem(
            code = "RU",
            flag = "🇷🇺",
            nameRu = "Россия",
            nameEn = "Russia",
            defaultLat = 43.5855,
            defaultLon = 39.7231,
            defaultZoom = 9.5,
            cities = listOf(
                WorldCityItem("Сочи", "Sochi", "Черное море", 43.5855, 39.7231, true, 11.5),
                WorldCityItem("Адлер", "Adler", "Черное море", 43.4278, 39.9239, true, 12.0),
                WorldCityItem("Новороссийск", "Novorossiysk", "Черное море (Порт)", 44.7154, 37.7616, true, 11.5),
                WorldCityItem("Геленджик", "Gelendzhik", "Черное море (Бухта)", 44.5611, 38.0768, true, 12.0),
                WorldCityItem("Анапа", "Anapa", "Черное море (Курорт)", 44.8949, 37.3163, true, 11.5),
                WorldCityItem("Туапсе", "Tuapse", "Черное море", 44.0986, 39.0764, true, 12.0),
                WorldCityItem("Лазаревское", "Lazarevskoye", "Черное море", 43.9069, 39.3303, true, 12.0),
                WorldCityItem("Ялта", "Yalta", "Крым (Южный берег)", 44.4952, 34.1663, true, 12.0),
                WorldCityItem("Севастополь", "Sevastopol", "Крым (Бухта)", 44.6166, 33.5254, true, 11.5),
                WorldCityItem("Владивосток", "Vladivostok", "Тихий океан / Японское море", 43.1155, 131.8855, true, 11.5),
                WorldCityItem("Санкт-Петербург", "Saint Petersburg", "Балтийское море / Финский залив", 59.9343, 30.3351, true, 11.0),
                WorldCityItem("Москва", "Moscow", "Центральная Россия", 55.7558, 37.6173, false, 10.5)
            )
        ),
        WorldCountryItem(
            code = "TR",
            flag = "🇹🇷",
            nameRu = "Турция",
            nameEn = "Turkey",
            defaultLat = 41.0027,
            defaultLon = 39.7168,
            defaultZoom = 9.5,
            cities = listOf(
                WorldCityItem("Трабзон", "Trabzon", "Черное море", 41.0027, 39.7168, true, 11.5),
                WorldCityItem("Ризе", "Rize", "Черное море", 41.0208, 40.5219, true, 12.0),
                WorldCityItem("Хопа", "Hopa", "Черное море", 41.4058, 41.4328, true, 12.5),
                WorldCityItem("Самсун", "Samsun", "Черное море", 41.2867, 36.3300, true, 11.5),
                WorldCityItem("Стамбул", "Istanbul", "Босфор / Мраморное море", 41.0082, 28.9784, true, 11.0),
                WorldCityItem("Анталья", "Antalya", "Средиземное море", 36.8969, 30.7133, true, 11.5),
                WorldCityItem("Бодрум", "Bodrum", "Эгейское море", 37.0344, 27.4305, true, 12.0),
                WorldCityItem("Измир", "Izmir", "Эгейское море", 38.4237, 27.1428, true, 11.0)
            )
        ),
        WorldCountryItem(
            code = "UA",
            flag = "🇺🇦",
            nameRu = "Украина",
            nameEn = "Ukraine",
            defaultLat = 46.4825,
            defaultLon = 30.7233,
            defaultZoom = 9.5,
            cities = listOf(
                WorldCityItem("Одесса", "Odesa", "Черное море", 46.4825, 30.7233, true, 11.5),
                WorldCityItem("Черноморск", "Chornomorsk", "Черное море", 46.3013, 30.6569, true, 12.0),
                WorldCityItem("Николаев", "Mykolaiv", "Южный Буг / Лиман", 46.9750, 31.9946, true, 11.5),
                WorldCityItem("Киев", "Kyiv", "Столица", 50.4501, 30.5234, false, 10.5)
            )
        ),
        WorldCountryItem(
            code = "BG",
            flag = "🇧🇬",
            nameRu = "Болгария",
            nameEn = "Bulgaria",
            defaultLat = 43.2141,
            defaultLon = 27.9147,
            defaultZoom = 9.5,
            cities = listOf(
                WorldCityItem("Варна", "Varna", "Черное море", 43.2141, 27.9147, true, 11.5),
                WorldCityItem("Бургас", "Burgas", "Черное море", 42.5048, 27.4626, true, 11.5),
                WorldCityItem("Созополь", "Sozopol", "Черное море", 42.4170, 27.6953, true, 12.0),
                WorldCityItem("София", "Sofia", "Столица", 42.6977, 23.3219, false, 11.0)
            )
        ),
        WorldCountryItem(
            code = "RO",
            flag = "🇷🇴",
            nameRu = "Румыния",
            nameEn = "Romania",
            defaultLat = 44.1792,
            defaultLon = 28.6498,
            defaultZoom = 9.5,
            cities = listOf(
                WorldCityItem("Констанца", "Constanta", "Черное море (Порт)", 44.1792, 28.6498, true, 11.5),
                WorldCityItem("Мамая", "Mamaia", "Черное море (Курорт)", 44.2464, 28.6225, true, 12.0),
                WorldCityItem("Бухарест", "Bucharest", "Столица", 44.4268, 26.1025, false, 10.5)
            )
        ),
        WorldCountryItem(
            code = "GR",
            flag = "🇬🇷",
            nameRu = "Греция",
            nameEn = "Greece",
            defaultLat = 37.9838,
            defaultLon = 23.7275,
            defaultZoom = 9.0,
            cities = listOf(
                WorldCityItem("Афины", "Athens", "Эгейское море", 37.9838, 23.7275, true, 11.0),
                WorldCityItem("Ираклион (Крит)", "Heraklion", "Крит / Средиземное море", 35.3387, 25.1442, true, 11.5),
                WorldCityItem("Родос", "Rhodes", "Эгейское море", 36.4349, 28.2175, true, 11.5),
                WorldCityItem("Салоники", "Thessaloniki", "Эгейское море", 40.6401, 22.9444, true, 11.0)
            )
        ),
        WorldCountryItem(
            code = "IT",
            flag = "🇮🇹",
            nameRu = "Италия",
            nameEn = "Italy",
            defaultLat = 41.9028,
            defaultLon = 12.4964,
            defaultZoom = 8.5,
            cities = listOf(
                WorldCityItem("Рим", "Rome", "Тирренское море", 41.9028, 12.4964, true, 11.0),
                WorldCityItem("Неаполь", "Naples", "Неаполитанский залив", 40.8518, 14.2681, true, 11.5),
                WorldCityItem("Венеция", "Venice", "Адриатическое море", 45.4408, 12.3155, true, 12.0),
                WorldCityItem("Палермо", "Palermo", "Сицилия / Средиземное море", 38.1157, 13.3615, true, 11.5)
            )
        ),
        WorldCountryItem(
            code = "ES",
            flag = "🇪🇸",
            nameRu = "Испания",
            nameEn = "Spain",
            defaultLat = 41.3879,
            defaultLon = 2.1699,
            defaultZoom = 8.5,
            cities = listOf(
                WorldCityItem("Барселона", "Barcelona", "Средиземное море", 41.3879, 2.1699, true, 11.0),
                WorldCityItem("Малага", "Malaga", "Коста-дель-Соль", 36.7213, -4.4214, true, 11.5),
                WorldCityItem("Валенсия", "Valencia", "Балеарское море", 39.4699, -0.3763, true, 11.0),
                WorldCityItem("Пальма (Майорка)", "Palma", "Балеарские о-ва", 39.5696, 2.6502, true, 11.5)
            )
        ),
        WorldCountryItem(
            code = "NO",
            flag = "🇳🇴",
            nameRu = "Норвегия",
            nameEn = "Norway",
            defaultLat = 60.3913,
            defaultLon = 5.3221,
            defaultZoom = 8.0,
            cities = listOf(
                WorldCityItem("Берген", "Bergen", "Норвежские фьорды", 60.3913, 5.3221, true, 11.0),
                WorldCityItem("Осло", "Oslo", "Осло-фьорд", 59.9139, 10.7522, true, 11.0),
                WorldCityItem("Тромсё", "Tromso", "Арктическое побережье", 69.6492, 18.9553, true, 11.5)
            )
        ),
        WorldCountryItem(
            code = "KZ",
            flag = "🇰🇿",
            nameRu = "Казахстан",
            nameEn = "Kazakhstan",
            defaultLat = 43.6480,
            defaultLon = 51.1722,
            defaultZoom = 8.5,
            cities = listOf(
                WorldCityItem("Актау", "Aktau", "Каспийское море", 43.6480, 51.1722, true, 11.5),
                WorldCityItem("Атырау", "Atyrau", "Каспийский бассейн", 47.0945, 51.9238, true, 11.0),
                WorldCityItem("Алматы", "Almaty", "Юг Казахстана", 43.2220, 76.8512, false, 10.5)
            )
        ),
        WorldCountryItem(
            code = "AZ",
            flag = "🇦🇿",
            nameRu = "Азербайджан",
            nameEn = "Azerbaijan",
            defaultLat = 40.4093,
            defaultLon = 49.8671,
            defaultZoom = 9.0,
            cities = listOf(
                WorldCityItem("Баку", "Baku", "Каспийское море (Бухта)", 40.4093, 49.8671, true, 11.5),
                WorldCityItem("Сумгаит", "Sumqayit", "Каспийское море", 40.5897, 49.6686, true, 12.0),
                WorldCityItem("Ленкорань", "Lankaran", "Южное побережье Каспия", 38.7543, 48.8506, true, 12.0)
            )
        ),
        WorldCountryItem(
            code = "AE",
            flag = "🇦🇪",
            nameRu = "ОАЭ",
            nameEn = "UAE",
            defaultLat = 25.2048,
            defaultLon = 55.2708,
            defaultZoom = 9.5,
            cities = listOf(
                WorldCityItem("Дубай", "Dubai", "Персидский залив", 25.2048, 55.2708, true, 11.5),
                WorldCityItem("Абу-Даби", "Abu Dhabi", "Персидский залив", 24.4539, 54.3773, true, 11.5)
            )
        ),
        WorldCountryItem(
            code = "EG",
            flag = "🇪🇬",
            nameRu = "Египет",
            nameEn = "Egypt",
            defaultLat = 27.2579,
            defaultLon = 33.8116,
            defaultZoom = 9.0,
            cities = listOf(
                WorldCityItem("Хургада", "Hurghada", "Красное море", 27.2579, 33.8116, true, 11.5),
                WorldCityItem("Шарм-эш-Шейх", "Sharm El Sheikh", "Красное море", 27.9158, 34.3299, true, 11.5),
                WorldCityItem("Александрия", "Alexandria", "Средиземное море", 31.2001, 29.9187, true, 11.0)
            )
        ),
        WorldCountryItem(
            code = "TH",
            flag = "🇹🇭",
            nameRu = "Таиланд",
            nameEn = "Thailand",
            defaultLat = 7.8804,
            defaultLon = 98.3923,
            defaultZoom = 9.0,
            cities = listOf(
                WorldCityItem("Пхукет", "Phuket", "Андаманское море", 7.8804, 98.3923, true, 11.5),
                WorldCityItem("Паттайя", "Pattaya", "Сиамский залив", 12.9276, 100.8771, true, 11.5),
                WorldCityItem("Самуи", "Koh Samui", "Сиамский залив", 9.5120, 100.0136, true, 11.5)
            )
        ),
        WorldCountryItem(
            code = "JP",
            flag = "🇯🇵",
            nameRu = "Япония",
            nameEn = "Japan",
            defaultLat = 35.6762,
            defaultLon = 139.6503,
            defaultZoom = 8.5,
            cities = listOf(
                WorldCityItem("Токио", "Tokyo", "Токийский залив / Тихий океан", 35.6762, 139.6503, true, 11.0),
                WorldCityItem("Осака", "Osaka", "Осакский залив", 34.6937, 135.5023, true, 11.0),
                WorldCityItem("Окинава", "Okinawa", "Восточно-Китайское море", 26.2124, 127.6809, true, 11.5)
            )
        ),
        WorldCountryItem(
            code = "US",
            flag = "🇺🇸",
            nameRu = "США",
            nameEn = "USA",
            defaultLat = 25.7617,
            defaultLon = -80.1918,
            defaultZoom = 8.5,
            cities = listOf(
                WorldCityItem("Майами", "Miami", "Атлантический океан", 25.7617, -80.1918, true, 11.0),
                WorldCityItem("Лос-Анджелес", "Los Angeles", "Тихий океан", 34.0522, -118.2437, true, 10.5),
                WorldCityItem("Нью-Йорк", "New York", "Атлантический океан", 40.7128, -74.0060, true, 10.5),
                WorldCityItem("Гонолулу (Гавайи)", "Honolulu", "Тихий океан", 21.3069, -157.8583, true, 11.5)
            )
        )
    )
}

@Composable
fun CountrySelectionDialog(
    onDismiss: () -> Unit,
    onSelectLocation: (name: String, lat: Double, lon: Double, zoom: Double) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCountryCode by remember { mutableStateOf("GE") }

    val currentCountry = remember(selectedCountryCode) {
        WorldCountriesDirectory.COUNTRIES.find { it.code == selectedCountryCode }
            ?: WorldCountriesDirectory.COUNTRIES.first()
    }

    // Filter cities based on search query or selected country
    val filteredCities = remember(searchQuery, selectedCountryCode) {
        if (searchQuery.isNotBlank()) {
            val q = searchQuery.trim().lowercase()
            WorldCountriesDirectory.COUNTRIES.flatMap { c ->
                c.cities.filter { city ->
                    city.nameRu.lowercase().contains(q) ||
                            city.nameEn.lowercase().contains(q) ||
                            c.nameRu.lowercase().contains(q)
                }.map { city -> Pair(c, city) }
            }
        } else {
            currentCountry.cities.map { city -> Pair(currentCountry, city) }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF071424),
            border = BorderStroke(1.5.dp, Color(0xFF00E5FF)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Public,
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ВЫБОР СТРАНЫ И ГОРОДА",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Мгновенный переход и прогноз туч, дождя, снега",
                                fontSize = 11.5.sp,
                                color = Color(0xFF81D4FA)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Поиск страны, города, моря...", color = Color(0xFF90A4AE), fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF00E5FF))
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color(0xFF1E3A56),
                        focusedContainerColor = Color(0xFF091B2C),
                        unfocusedContainerColor = Color(0xFF091B2C)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Horizontal Country Chips Row
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(WorldCountriesDirectory.COUNTRIES) { country ->
                        val isSelected = country.code == selectedCountryCode && searchQuery.isBlank()
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) Color(0xFF00E5FF) else Color(0xFF0C2238),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF00E5FF) else Color(0xFF1E3A56)
                            ),
                            modifier = Modifier.clickable {
                                selectedCountryCode = country.code
                                searchQuery = ""
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = country.flag, fontSize = 15.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = country.nameRu,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFF040E1B) else Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Entire Country Quick Center Button
                if (searchQuery.isBlank()) {
                    Button(
                        onClick = {
                            onSelectLocation(
                                currentCountry.nameRu,
                                currentCountry.defaultLat,
                                currentCountry.defaultLon,
                                currentCountry.defaultZoom
                            )
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0E3252),
                            contentColor = Color(0xFF00E5FF)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = currentCountry.flag, fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Вся ${currentCountry.nameRu} (Обзор страны)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Cities & Regions List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredCities) { (country, city) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0A1C2E),
                            border = BorderStroke(1.dp, Color(0xFF1A3959)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectLocation(
                                        "${city.nameRu} (${country.nameRu})",
                                        city.latitude,
                                        city.longitude,
                                        city.zoomLevel
                                    )
                                    onDismiss()
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = country.flag, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = city.nameRu,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${city.regionRu} • ${country.nameRu}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF81D4FA)
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = if (city.isCoastal) Color(0x3300E5FF) else Color(0x33B0BEC5),
                                    border = BorderStroke(
                                        1.dp,
                                        if (city.isCoastal) Color(0xFF00E5FF) else Color(0xFF78909C)
                                    ),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (city.isCoastal) "🌊" else "📍",
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
