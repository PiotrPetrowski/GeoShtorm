package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.OceanTeal
import com.example.ui.viewmodel.MarineUiState
import com.example.util.AppLanguage

data class MarineRigSetup(
    val id: String,
    val titleRu: String,
    val titleEn: String,
    val titleKa: String,
    val targetFishRu: String,
    val targetFishEn: String,
    val targetFishKa: String,
    val rodTestRu: String,
    val lineLeaderRu: String,
    val hookRigRu: String,
    val tacticsRu: String
)

data class TackleChecklistItem(
    val id: String,
    val titleRu: String,
    val categoryRu: String,
    val isChecked: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TackleScreen(
    uiState: MarineUiState
) {
    val lang = uiState.currentLanguage

    var expandedRigId by remember { mutableStateOf<String?>("rockfishing") }
    var isAddTackleDialogOpen by remember { mutableStateOf(false) }

    val rigsList = remember {
        listOf(
            MarineRigSetup(
                id = "rockfishing",
                titleRu = "Рокфишинг & Ультралайт (Light Game)",
                titleEn = "Rockfishing & Ultralight",
                titleKa = "როკფიშინგი & ულტრალაითი",
                targetFishRu = "Ставрида, скорпена, горбыль, морской окунь",
                targetFishEn = "Horse mackerel, scorpionfish, corvina",
                targetFishKa = "სტავრიდა, სკორპენა, გორბილი",
                rodTestRu = "Спиннинг 2.1-2.4м, тест 0.5-5г / 1-7г (Solid/Tubular)",
                lineLeaderRu = "Шнур PE 0.2-0.4 + Поводок флюорокарбон 0.14-0.18мм (1-1.5м)",
                hookRigRu = "Джиг-головки 1.5-3.5г, шарнирный монтаж (чебурашка) с офсетным крючком #8-#10",
                tacticsRu = "Ступенчатая проводка у дна в сумерках и ночью вдоль пирсов, волнорезов и каменных гряд."
            ),
            MarineRigSetup(
                id = "sabiki",
                titleRu = "Самодур на ставриду и сельдь (Sabiki Rig)",
                titleEn = "Sabiki Rig for Mackerel",
                titleKa = "სამოდური სტავრიდისთვის",
                targetFishRu = "Ставрида, селедка, луфарь",
                targetFishEn = "Mackerel, herring, bluefish",
                targetFishKa = "სტავრიდა, ქაშაყი, ლუფარი",
                rodTestRu = "Спиннинг или серфовое удилище 2.7-3.6м, тест 20-60г",
                lineLeaderRu = "Основная леска 0.25-0.30мм, ставка с 5-8 поводками из флюорокарбона 0.16мм",
                hookRigRu = "Крючки с люрексом, пером или мобискином #6-#8, концевое грузило капля 25-50г",
                tacticsRu = "Дальний заброс в море, поиск горизонта стоянки стаи широкими взмахами удилища."
            ),
            MarineRigSetup(
                id = "surf_mullet",
                titleRu = "Донная снасть на кефаль и барабульку",
                titleEn = "Bottom Rig for Mullet & Red Mullet",
                titleKa = "ფსკერული ანკესი კეფალისთვის",
                targetFishRu = "Кефаль, лобан, сингиль, барабулька",
                targetFishEn = "Mullet, red mullet",
                targetFishKa = "კეფალი, ბარაბულკა",
                rodTestRu = "Фидер или легкий серф 3.6-4.2м, тест 40-100г",
                lineLeaderRu = "Мононить 0.28-0.35мм + поводки 0.18мм с микропенопластом зеленого цвета",
                hookRigRu = "Крючки с длинным цевьем #8-#10, пенопластовые поплавки поднимают насадку от крабов",
                tacticsRu = "Заброс на песчаные отмели за полосу прибоя. Насадка — морской червь (нереис)."
            ),
            MarineRigSetup(
                id = "bombarda",
                titleRu = "Бомбарда (Сбирулино) на саргана",
                titleEn = "Floating Bombarda for Garfish",
                titleKa = "მცურავი ბომბარდა სარგანისთვის",
                targetFishRu = "Сарган, луфарь, ставрида",
                targetFishEn = "Garfish, bluefish",
                targetFishKa = "სარგანი, ლუფარი",
                rodTestRu = "Матчевое / Спиннинговое удилище 3.9-4.5м, тест 20-40г",
                lineLeaderRu = "Плавающая бомбарда 25-35г + длинный флюорокарбоновый поводок 1.8-2.2м (0.14мм)",
                hookRigRu = "Тонкий крючок #10-#12 с полоской мяса креветки или брюшка рыбы",
                tacticsRu = "Медленная поверхностная проводка с короткими подергиваниями (твичинг)."
            )
        )
    }

    val tackleChecklist = remember {
        mutableStateListOf(
            TackleChecklistItem("1", "Флюорокарбон 0.14мм, 0.18мм, 0.22мм", "Лески", true),
            TackleChecklistItem("2", "Джиг-головки 1.5г, 2.5г, 3.5г", "Джиг", true),
            TackleChecklistItem("3", "Морские пилькеры 7г, 12г, 18г (Серебро/Розовый)", "Приманки", true),
            TackleChecklistItem("4", "Силиконовые черви Marukyu Power Isome", "Приманки", true),
            TackleChecklistItem("5", "Самодуры на ставриду с люрексом (2-3 шт.)", "Монтажи", false),
            TackleChecklistItem("6", "Грузила-капли морские 30г, 45г, 60г", "Грузила", false),
            TackleChecklistItem("7", "Крючки морские с антикоррозией #6, #8, #10", "Крючки", true),
            TackleChecklistItem("8", "Экстрактор / Зажим для безопасного снятия скорпены", "Инструменты", true),
            TackleChecklistItem("9", "Налобный фонарь с красным светом (для ночи)", "Экипировка", true),
            TackleChecklistItem("10", "Челюстной захват (Липгрип) и рыболовный нож", "Инструменты", false)
        )
    }

    val checkedCount = tackleChecklist.count { it.isChecked }
    val totalCount = tackleChecklist.size

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Card: Tackle Box Overview & Checklist Progress
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandNavyPrimary),
                    elevation = CardDefaults.cardElevation(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(OceanTeal.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "🧰", fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.RUSSIAN -> "ЯЩИК СНАСТЕЙ"
                                            AppLanguage.ENGLISH -> "TACKLE BOX CHECKLIST"
                                            AppLanguage.GEORGIAN -> "აღჭურვილობის ყუთი"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OceanTeal,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.RUSSIAN -> "Готовность к выходу в море"
                                            AppLanguage.ENGLISH -> "Sea Outing Readiness"
                                            AppLanguage.GEORGIAN -> "ზღვაში გასვლის მზადყოფნა"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = OceanTeal.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, OceanTeal)
                            ) {
                                Text(
                                    text = "$checkedCount / $totalCount",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OceanTeal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.RUSSIAN -> "Проверьте оснастки, поводки и защитные инструменты перед выходом на камни или волнорез."
                                AppLanguage.ENGLISH -> "Check your rigs, leaders and safety gear before fishing from rocks or breakwaters."
                                AppLanguage.GEORGIAN -> "შეამოწმეთ აღჭურვილობა ზღვაში გასვლამდე."
                            },
                            fontSize = 12.sp,
                            color = Color(0xFFB0BEC5)
                        )
                    }
                }
            }

            // Marine Rig Blueprints & Setups Section
            item {
                Text(
                    text = when (lang) {
                        AppLanguage.RUSSIAN -> "Морские монтажи и оснастки"
                        AppLanguage.ENGLISH -> "Marine Rigs & Setups"
                        AppLanguage.GEORGIAN -> "საზღვაო მონტაჟები"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(rigsList) { rig ->
                val isExpanded = expandedRigId == rig.id

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedRigId = if (isExpanded) null else rig.id
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rig.titleRu,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Целевая рыба: ${rig.targetFishRu}",
                                    fontSize = 11.sp,
                                    color = OceanTeal
                                )
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "🎣 Удилище: ${rig.rodTestRu}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "🧵 Леска и поводок: ${rig.lineLeaderRu}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "🪝 Оснастка: ${rig.hookRigRu}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = OceanTeal.copy(alpha = 0.1f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "💡 Тактика: ${rig.tacticsRu}",
                                        fontSize = 11.sp,
                                        color = OceanTeal,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Tackle Checklist
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.RUSSIAN -> "Чек-лист экипировки в море"
                            AppLanguage.ENGLISH -> "Sea Tackle Checklist"
                            AppLanguage.GEORGIAN -> "აღჭურვილობის ჩეკლისტი"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Button(
                        onClick = { isAddTackleDialogOpen = true },
                        colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.RUSSIAN -> "Добавить"
                                AppLanguage.ENGLISH -> "Add Item"
                                AppLanguage.GEORGIAN -> "დამატება"
                            },
                            fontSize = 12.sp
                        )
                    }
                }
            }

            items(tackleChecklist) { item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isChecked)
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        else
                            MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val idx = tackleChecklist.indexOf(item)
                                if (idx != -1) {
                                    tackleChecklist[idx] = item.copy(isChecked = !item.isChecked)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isChecked,
                            onCheckedChange = { checked ->
                                val idx = tackleChecklist.indexOf(item)
                                if (idx != -1) {
                                    tackleChecklist[idx] = item.copy(isChecked = checked)
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = OceanTeal,
                                checkmarkColor = Color.White
                            )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.titleRu,
                                fontSize = 13.sp,
                                fontWeight = if (item.isChecked) FontWeight.Normal else FontWeight.Medium,
                                textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (item.isChecked) Color(0xFF90A4AE) else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.categoryRu,
                                fontSize = 10.sp,
                                color = OceanTeal
                            )
                        }

                        IconButton(
                            onClick = { tackleChecklist.remove(item) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Удалить",
                                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog for adding custom gear
    if (isAddTackleDialogOpen) {
        var newTitle by remember { mutableStateOf("") }
        var newCat by remember { mutableStateOf("Снасти") }

        AlertDialog(
            onDismissRequest = { isAddTackleDialogOpen = false },
            title = {
                Text(text = "Добавить снасть в чек-лист", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Название (например: Пилькер 15г)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newCat,
                        onValueChange = { newCat = it },
                        label = { Text("Категория (Приманки / Лески / Защита)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            tackleChecklist.add(
                                TackleChecklistItem(
                                    id = System.currentTimeMillis().toString(),
                                    titleRu = newTitle.trim(),
                                    categoryRu = if (newCat.isNotBlank()) newCat.trim() else "Снасти",
                                    isChecked = false
                                )
                            )
                            isAddTackleDialogOpen = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OceanTeal)
                ) {
                    Text("Добавить")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddTackleDialogOpen = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
