package com.example.data.model

data class HabitatSpot(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val description: String
)

enum class SurvivalCategory(
    val titleRu: String,
    val iconEmoji: String,
    val subtitleRu: String
) {
    FORAGING_HARVEST("Что добыть", "🧺", "Добыча еды, соли, смолы, раков, моллюсков, трав и дичи"),
    SEA_SURVIVAL("В море", "🌊", "Опреснение воды, крушение, плот, ежи, рапаны, гипотермия"),
    FORAGING_FOREST("В лесу", "🌲", "Грибы, ягоды, живица, желуди, березовый сок, силки"),
    MOUNTAIN_SURVIVAL("В горах", "⛰️", "Горная болезнь, высокогорный чай, скрытая вода, молнии"),
    FIELD_FISHING("Дикая рыбалка", "🎣", "Снасти из веток, ловушки-верши, раки, наживка, копчение"),
    SURVIVAL("Выживание", "🏕", "Укрытия, лавины, болота, правила трёх, сигналы SOS"),
    FIRST_AID("Первая помощь", "🩹", "Кровотечения, укусы, переохлаждение, жгуты, СЛР"),
    FIRE("Огонь", "🔥", "Ферроцерий, лук, дакота, линзы, нодья, розжиг в дождь и ветер"),
    WATER("Вода", "💧", "Угольная фильтрация, транспирация, колодцы, роса, опреснение"),
    ORIENTATION("Ориентирование", "🧭", "Компас, солнце, звёзды, тень, ориентиры если заблудился")
}

data class SurvivalGuideItem(
    val id: String,
    val category: SurvivalCategory,
    val title: String,
    val iconEmoji: String,
    val dangerLevel: String, // "СМЕРТЕЛЬНО", "ВЫСОКИЙ РИСК", "ВАЖНО", "БАЗОВЫЙ НАВЫК"
    val summary: String,
    val steps: List<String>,
    val whatNotToDo: List<String> = emptyList(),
    val proTips: String? = null,
    val habitatDescription: String? = null,
    val habitatSpots: List<HabitatSpot> = emptyList(),
    val imageUrl: String? = null,
    val nativeRegions: List<String> = emptyList(),
    val scientificName: String? = null
)

object SurvivalEncyclopediaDatabase {

    val allGuides: List<SurvivalGuideItem> by lazy {
        SurvivalSkillsData.guides
    }

    fun getByCategory(category: SurvivalCategory): List<SurvivalGuideItem> {
        return if (category == SurvivalCategory.FORAGING_HARVEST) {
            allGuides.filter { guide ->
                guide.id.contains("foraging") || guide.id.contains("harvesting") || guide.id.contains("trap") ||
                guide.id.contains("bait") || guide.id.contains("mushrooms") || guide.id.contains("berries") ||
                guide.id.contains("resin") || guide.id.contains("acorns") || guide.id.contains("tea") ||
                guide.id.contains("baking") || guide.id.contains("crayfish") || guide.id.contains("salt") ||
                guide.id.contains("mussels") || guide.id.contains("urchin") || guide.id.contains("rapana") ||
                guide.id.contains("shrimp") || guide.id.contains("cattail") || guide.id.contains("snares")
            }
        } else {
            allGuides.filter { it.category == category }
        }
    }

    fun getById(id: String): SurvivalGuideItem? {
        return allGuides.find { it.id == id }
    }
}
