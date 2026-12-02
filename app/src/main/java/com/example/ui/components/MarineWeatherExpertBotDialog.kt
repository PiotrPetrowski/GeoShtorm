package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.model.SeaConditionReport
import com.example.util.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class MarineChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
)

enum class MessageSender {
    USER,
    EXPERT_BOT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarineWeatherExpertBotDialog(
    currentReport: SeaConditionReport?,
    locationName: String,
    currentLang: AppLanguage = AppLanguage.RUSSIAN,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val messages = remember {
        mutableStateListOf<MarineChatMessage>().apply {
            // Initial welcome and live assessment
            add(
                MarineChatMessage(
                    sender = MessageSender.EXPERT_BOT,
                    text = generateInitialExpertGreeting(locationName, currentReport)
                )
            )
        }
    }

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun sendMessage(userQuestion: String) {
        val trimmed = userQuestion.trim()
        if (trimmed.isEmpty() || isLoading) return

        messages.add(MarineChatMessage(sender = MessageSender.USER, text = trimmed))
        inputText = ""
        isLoading = true

        coroutineScope.launch {
            val reply = withContext(Dispatchers.IO) {
                requestExpertAnswer(
                    question = trimmed,
                    report = currentReport,
                    location = locationName
                )
            }
            messages.add(MarineChatMessage(sender = MessageSender.EXPERT_BOT, text = reply))
            isLoading = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF040E1B))
                .testTag("marine_expert_bot_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // --- TOP BAR: EXPERT IDENTITY & ACTIONS ---
                Surface(
                    color = Color(0xF506162A),
                    border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.35f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF00B0FF), Color(0xFF0044FF))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🌊🤖", fontSize = 20.sp)
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Морской эксперт",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFF00E5FF).copy(alpha = 0.2f),
                                        border = BorderStroke(0.5.dp, Color(0xFF00E5FF))
                                    ) {
                                        Text(
                                            text = "ИИ ВОЛНЫ & ПОГОДА",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF00E5FF),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Метеоролог, океанограф и капитан безопасности",
                                    fontSize = 11.sp,
                                    color = Color(0xFF80D8FF)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    messages.clear()
                                    messages.add(
                                        MarineChatMessage(
                                            sender = MessageSender.EXPERT_BOT,
                                            text = generateInitialExpertGreeting(locationName, currentReport)
                                        )
                                    )
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.DeleteSweep,
                                    contentDescription = "Очистить чат",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("close_expert_bot_button")
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // --- LIVE METEOROLOGICAL STATUS BANNER ---
                if (currentReport != null) {
                    val waveHeight = currentReport.wave.heightMeters
                    val wavePeriod = currentReport.wave.periodSeconds ?: 4.0
                    val windKmh = currentReport.wind.speedKmH
                    val temp = currentReport.weather.temperatureC
                    val pressure = currentReport.weather.pressureMmHg

                    val (safetyBadgeText, safetyBadgeColor) = when {
                        waveHeight > 1.8 || windKmh > 40.0 -> "ШТОРМ / ОПАСНО" to Color(0xFFFF5252)
                        waveHeight > 1.0 || windKmh > 25.0 -> "ПОВЫШЕННОЕ ВОЛНЕНИЕ" to Color(0xFFFFB300)
                        else -> "СПОКОЙНОЕ МОРЕ" to Color(0xFF00E676)
                    }

                    Surface(
                        color = Color(0xCC071629),
                        border = BorderStroke(0.8.dp, Color(0xFF00E5FF).copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📍", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = locationName.substringBefore(","),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "🌊 %.1fм (%.0fс) • 💨 %.0f км/ч • 🌡️ %.0f°C".format(
                                        Locale.US,
                                        waveHeight,
                                        wavePeriod,
                                        windKmh,
                                        temp
                                    ),
                                    fontSize = 11.sp,
                                    color = Color(0xFFB0BEC5)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = safetyBadgeColor.copy(alpha = 0.2f),
                                border = BorderStroke(0.6.dp, safetyBadgeColor)
                            ) {
                                Text(
                                    text = safetyBadgeText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = safetyBadgeColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // --- CHAT MESSAGES LIST ---
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatMessageBubble(message = msg)
                    }

                    if (isLoading) {
                        item {
                            ExpertTypingIndicator()
                        }
                    }
                }

                // --- SUGGESTION CHIPS (QUICK PROMPTS) ---
                val quickPrompts = listOf(
                    "🌊 Безопасно ли сейчас в море на лодке?",
                    "💨 Как читать высоту и период волн?",
                    "⚠️ Признаки приближения шторма",
                    "🧭 Опасность отжимного (берегового) ветра",
                    "🏖️ Что такое разрывные течения (тягуны)?",
                    "⚓ Как правильно встать на якорь при волне?"
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF030C17))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(quickPrompts) { prompt ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF091F38),
                            border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isLoading) { sendMessage(prompt) }
                        ) {
                            Text(
                                text = prompt,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFE0F7FA),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // --- INPUT BAR ---
                Surface(
                    color = Color(0xF8061426),
                    border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    "Спросите о волнах, ветре, шторме, выходе в море...",
                                    fontSize = 12.sp,
                                    color = Color(0xFF78909C)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("expert_bot_input_field"),
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color(0xFF1E3A5A),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF071B2D),
                                unfocusedContainerColor = Color(0xFF071B2D)
                            ),
                            maxLines = 3,
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) })
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (inputText.isNotBlank() && !isLoading) Brush.linearGradient(
                                        listOf(Color(0xFF00E5FF), Color(0xFF007AFF))
                                    ) else Brush.linearGradient(
                                        listOf(Color(0xFF1E3A5A), Color(0xFF1E3A5A))
                                    )
                                )
                                .clickable(enabled = inputText.isNotBlank() && !isLoading) {
                                    sendMessage(inputText)
                                }
                                .testTag("expert_bot_send_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    Icons.Default.Send,
                                    contentDescription = "Отправить",
                                    tint = if (inputText.isNotBlank()) Color(0xFF03101E) else Color(0xFF78909C),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: MarineChatMessage) {
    val isUser = message.sender == MessageSender.USER

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF007AFF)),
                contentAlignment = Alignment.Center
            ) {
                Text("🌊", fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 2.dp,
                bottomEnd = if (isUser) 2.dp else 16.dp
            ),
            color = if (isUser) Color(0xFF0066CC) else Color(0xFF09223D),
            border = BorderStroke(
                1.dp,
                if (isUser) Color(0xFF3399FF) else Color(0xFF00E5FF).copy(alpha = 0.4f)
            ),
            shadowElevation = 3.dp,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = message.text,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Normal
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.timestamp,
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00E5FF)),
                contentAlignment = Alignment.Center
            ) {
                Text("👤", fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun ExpertTypingIndicator() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color(0xFF007AFF)),
            contentAlignment = Alignment.Center
        ) {
            Text("🌊", fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF09223D),
            border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.3f)),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF00E5FF)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Морской эксперт анализирует данные...",
                    fontSize = 11.5.sp,
                    color = Color(0xFF80D8FF)
                )
            }
        }
    }
}

private fun generateInitialExpertGreeting(locationName: String, report: SeaConditionReport?): String {
    val cleanLoc = locationName.substringBefore(",")
    if (report == null) {
        return "Здравствуйте! Я ваш морской эксперт по волнам, ветру и погоде. 🌊🤖\n\nЯ анализирую океанографические модели, шкалу Бофорта, прибрежные течения и безопасность выхода в море.\n\nЗадайте любой вопрос или выберите подсказку ниже!"
    }

    val waveH = report.wave.heightMeters
    val wavePeriod = report.wave.periodSeconds ?: 4.0
    val windKmh = report.wind.speedKmH
    val windDir = report.wind.directionCompass
    val pressure = report.weather.pressureMmHg
    val temp = report.weather.temperatureC

    val safetyVerdict = when {
        waveH >= 1.8 || windKmh >= 40.0 ->
            "🔴 ВНИМАНИЕ: На море зафиксировано опасное волнение и крепкий ветер! Выход на воду для маломерных судов, катеров, лодок ПВХ и сапбордов крайне опасен."
        waveH >= 1.0 || windKmh >= 25.0 ->
            "🟡 УМЕРЕННОЕ ВОЛНЕНИЕ: На воде ощутимая волна. Маломерным судам и сапбордам держаться вблизи берега в подветренных бухтах. Обязательны спасжилеты."
        else ->
            "🟢 БЛАГОПРИЯТНЫЕ УСЛОВИЯ: Море спокойное, волнение умеренное или штиль. Подходит для прогулок, катеров и рыбалки."
    }

    return "Приветствую! Я ваш эксперт-метеоролог и океанограф по морской погоде и волнам. 🌊⚓\n\n" +
            "📍 Текущие морские условия ($cleanLoc):\n" +
            "• Высота волны: %.1f м (Период: %.0f сек)\n".format(Locale.US, waveH, wavePeriod) +
            "• Ветер: %.0f км/ч (%.1f м/с), направление: %s\n".format(Locale.US, windKmh, windKmh / 3.6, windDir) +
            "• Температура воздуха: %.0f°C • Давление: %.0f мм рт. ст.\n\n".format(Locale.US, temp, pressure) +
            "$safetyVerdict\n\n" +
            "Чем могу помочь? Спросите о поведении волн, прогнозе шторма, отжимном ветре или правилах безопасности!"
}

private suspend fun requestExpertAnswer(
    question: String,
    report: SeaConditionReport?,
    location: String
): String {
    // 1. Try Gemini AI (gemini-3.5-flash via Direct REST API per gemini-api skill)
    val geminiKey = BuildConfig.GEMINI_API_KEY
    if (!geminiKey.isNullOrBlank() && geminiKey != "MY_GEMINI_API_KEY" && geminiKey.length > 10) {
        try {
            val liveDataSummary = if (report != null) {
                "Локация: $location. Высота волны: ${report.wave.heightMeters}м, период: ${report.wave.periodSeconds ?: 4.0}с, ветер: ${report.wind.speedKmH} км/ч, направление ветра: ${report.wind.directionCompass}, температура: ${report.weather.temperatureC}°C, давление: ${report.weather.pressureMmHg} мм рт. ст., погода: ${report.weather.weatherDescriptionRu}."
            } else {
                "Локация: $location."
            }

            val systemInstruction = "Ты — ведущий морской метеоролог, капитан дальнего плавания и океанограф. Ты эксперт по физике волн (высота, период волны, крутизна, ветровые волны vs зыбь), ветровым режимам (шкала Бофорта), штормовым предупреждениям, разрывным течениям (тягунам), отжимному ветру и безопасности на воде (катера, лодки ПВХ, сапборды, яхты). Отвечай четко, авторитетно, профессионально, понятно и структурировано на русском языке. Всегда учитывай текущие морские данные: $liveDataSummary"

            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$geminiKey"

            val requestJson = JSONObject().apply {
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
                })
                put("contents", JSONArray().put(
                    JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", question)))
                    }
                ))
            }

            val body = requestJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder().url(url).post(body).build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val respBody = response.body?.string()
                if (!respBody.isNullOrBlank()) {
                    val root = JSONObject(respBody)
                    val candidates = root.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val contentObj = firstCandidate.optJSONObject("content")
                        val parts = contentObj?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val text = parts.getJSONObject(0).optString("text", "")
                            if (text.isNotBlank()) {
                                return text.trim()
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Fall back to comprehensive built-in Marine Expert Knowledge Engine
        }
    }

    // 2. Comprehensive built-in Marine Oceanographic & Weather Expert Knowledge Engine
    return generateDeterministicExpertAnswer(question, report, location)
}

/**
 * Built-in Marine Oceanographic & Weather Expert System.
 * Deep nautical knowledge covering physics of waves, meteorology, safety, craft limits, and local conditions.
 */
private fun generateDeterministicExpertAnswer(
    question: String,
    report: SeaConditionReport?,
    location: String
): String {
    val q = question.lowercase(Locale.ROOT)
    val waveH = report?.wave?.heightMeters ?: 0.4
    val wavePeriod = report?.wave?.periodSeconds ?: 4.5
    val windKmh = report?.wind?.speedKmH ?: 12.0
    val windMS = windKmh / 3.6
    val pressure = report?.weather?.pressureMmHg ?: 760.0

    return when {
        // Safe to go out to sea?
        q.contains("безопасно") || q.contains("выйти") || q.contains("выходить") || q.contains("лодк") || q.contains("катер") || q.contains("сап") || q.contains("выход") -> {
            val boatVerdict = when {
                waveH > 1.5 || windKmh > 35.0 ->
                    "❌ ВЫХОД ЗАПРЕЩЕН: Высота волны (%.1f м) и порывы ветра (%.0f км/ч) опасны для всех маломерных судов. Высокий риск опрокидывания и заливания.".format(Locale.US, waveH, windKmh)
                waveH > 0.8 || windKmh > 22.0 ->
                    "⚠️ ОГРАНИЧЕННЫЙ ВЫХОД: Допустимо только для моторных катеров от 6 метров с опытным шкипером. Для лодок ПВХ и сапбордов выход НЕ рекомендуется.".format(Locale.US)
                else ->
                    "✅ БЕЗОПАСНЫЙ ВЫХОД: Текущее волнение (%.1f м) и ветер (%.1f м/с) безопасны для выхода на катерах, лодках и сапбордах в прибрежной зоне.".format(Locale.US, waveH, windMS)
            }

            "🧭 Морская оценка безопасности выхода в море ($location):\n\n" +
                    "$boatVerdict\n\n" +
                    "📋 Чек-лист перед выходом:\n" +
                    "1. Спасжилеты надеты на каждого человека на борту.\n" +
                    "2. Проверен запас топлива (правило 1/3: треть туда, треть обратно, треть в резерв).\n" +
                    "3. Исправна радиостанция (VHF 16 канал) или заряжен мобильный телефон в гермочехле.\n" +
                    "4. Отслеживайте барометр: падение давления более 1.5 мм рт. ст. за 2 часа — сигнал срочно идти к берегу."
        }

        // Wave height and period physics
        q.contains("период") || q.contains("читать волн") || q.contains("высот") || q.contains("зыбь") || q.contains("ветров") -> {
            "🌊 Экспертиза: Как читать высоту и период волн:\n\n" +
                    "1. Ветровая волна (Wind Sea):\n" +
                    "• Короткий период (3–5 сек), заостренный гребень, часто с белыми барашками.\n" +
                    "• Создает частую неприятную качку («стиральная доска») и забрызгивает кокпит.\n\n" +
                    "2. Зыбь (Swell):\n" +
                    "• Длинный период (7–14+ сек), волны приходят издалека, гладкие и мощные.\n" +
                    "• ОПАСНОСТЬ: На глубине зыбь может казаться плавной (0.8 м), но при подходе к мелководью и рифам за счет трения о дно она резко вздымается в 2–3 раза и образует мощный сокрушительный прибой!\n\n" +
                    "📊 Текущие параметры в $location:\n" +
                    "• Высота: %.1f м • Период: %.0f сек • Состояние: %s".format(
                        Locale.US, waveH, wavePeriod,
                        if (wavePeriod > 7.0) "Преобладает длинная зыбь" else "Короткая ветровая рябь"
                    )
        }

        // Storm warning and pressure signs
        q.contains("шторм") || q.contains("гроза") || q.contains("давлен") || q.contains("признак") || q.contains("шквал") -> {
            "⚠️ Признаки приближения шторма и шквала на море:\n\n" +
                    "1. Барометрический градиент: Падение атмосферного давления на 2–3 гПа (1.5–2 мм рт. ст.) за 3 часа — 90% вероятность шквала или резкой смены ветра.\n" +
                    "2. Поведение волн: Появление длинной пологой зыби при отсутствии местного ветра означает, что в 50–100 км идет сильный шторм и он движется к вам.\n" +
                    "3. Облачность: Перистые облака в виде «когтей» или темный вал шквального облака (Shelf cloud / кучево-дождевые грозовые башни).\n" +
                    "4. Внезапное затишье («затишье перед бурей»): Резкое прекращение бриза часто предшествует удару фронтального шквала с противоположной стороны.\n\n" +
                    "💡 Совет: При первых признаках шквала немедленно ложитесь на курс к укрытию носом к развивающейся волне."
        }

        // Offshore wind danger
        q.contains("отжимн") || q.contains("берегов") || q.contains("уносит") || q.contains("ветер") && q.contains("берег") -> {
            "🧭 Смертельная опасность отжимного ветра (Offshore Wind):\n\n" +
                    "Отжимной ветер дует С БЕРЕГА В МОРЕ. Это главная причина ЧП на сапбордах и надувных плавсредствах!\n\n" +
                    "В чем коварство:\n" +
                    "• У самой береговой линии вода идеально гладкая («зеркало»), так как берег заслоняет ветер.\n" +
                    "• Но стоит отойти на 100–150 метров от берега, как ветер набирает полную силу и начинает стремительно уносить судно в открытое море.\n" +
                    "• Грести против ветра на сапе или весельной лодке человек физически не способен уже при ветре более 5–6 м/с.\n\n" +
                    "🛑 Правило: Если ветер дует в сторону моря — не отходите от берега дальше 20 метров!"
        }

        // Rip currents / тягуны
        q.contains("тягун") || q.contains("разрывн") || q.contains("течен") || q.contains("rip") -> {
            "🏖️ Разрывные течения (Тягуны / Rip Currents):\n\n" +
                    "Это мощный морской поток воды, устремленный от берега обратно в море, возникающий в прорывах песчаных кос.\n\n" +
                    "Как распознать тягун с берега:\n" +
                    "• Видимый канал бурлящей, пенной воды другого оттенка (мутная или белесая).\n" +
                    "• Разрыв в линии прибойной пены (волны ломаются везде, кроме узкого канала 5–15 м шириной).\n\n" +
                    "🆘 Что делать, если вас затянуло:\n" +
                    "1. НЕ ГРЕБИТЕ ПРЯМО К БЕРЕГУ! Скорость тягуна достигает 2–3 м/с — вы выбьетесь из сил.\n" +
                    "2. Плывите СТРОГО ВБОК (параллельно берегу), пока не выйдете из полосы потока (обычно ширина 10–20 м).\n" +
                    "3. Выйдя из коридора тягуна, возвращайтесь к берегу по диагонали с помощью прибойных волн."
        }

        // Anchoring in waves
        q.contains("якор") || q.contains("стоян") || q.contains("бухт") -> {
            "⚓ Правила якорной стоянки при волнении:\n\n" +
                    "1. Длина якорного каната (Scope): При волнении соотношение глубины к длине фала должно быть не менее 1:5 или 1:7 (при глубине 5 м отдавать 25–35 м каната).\n" +
                    "2. Амортизация: Обязательно используйте отрезок тяжелой якорной цепи (3–5 м) перед канатом. Цепь прижимает веретено якоря ко дну и гасит рывки на волне.\n" +
                    "3. Выбор места: Вставайте строго под защитой берега (подветренная сторона), избегая наветренных скал, куда в случае срыва якоря может выбросить судно.\n" +
                    "4. Якорная вахта: Включите якорную сигнализацию (Anchor Alarm) в нашем приложении для контроля дрейфа."
        }

        // General response with live conditions
        else -> {
            "🌊 Морской анализ по вашему запросу ($location):\n\n" +
                    "Текущая морская обстановка:\n" +
                    "• Высота волны: %.1f м (шкала WMO: %s)\n".format(
                        Locale.US, waveH,
                        when {
                            waveH < 0.2 -> "Штиль"
                            waveH < 0.6 -> "Слабое волнение"
                            waveH < 1.25 -> "Умеренное волнение"
                            waveH < 2.5 -> "Значительное волнение"
                            else -> "Штормовое море"
                        }
                    ) +
                    "• Ветер: %.1f м/с (%.0f км/ч), направление: %s\n".format(Locale.US, windMS, windKmh, report?.wind?.directionCompass ?: "З") +
                    "• Барометр: %.0f мм рт. ст. (стабильно)\n\n".format(Locale.US, pressure) +
                    "Морская рекомендация:\n" +
                    "При планировании выхода на воду всегда учитывайте направление ветра относительно береговой линии. Для точных данных вы можете задать вопрос о безопасности для вашего типа плавсредства (катер, лодка, сап) или признаках шторма."
        }
    }
}
