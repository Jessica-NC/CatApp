package com.example.catapp.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Leitura dos dados antigos, que eram guardados em SharedPreferences (JSON).
 * Só serve para passar esses dados para o banco SQLite na primeira vez que o app abre
 * depois da atualização (veja CatDatabase).
 */
object LegacyLifePrefs {
    private const val PREFS_NAME = "catapp_life_prefs"
    private const val KEY_LIFE_JSON = "life_json"

    fun load(context: Context): LifeData {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LIFE_JSON, null) ?: return LifeData()

        return try {
            val root = JSONObject(raw)
            LifeData(
                feeding = root.objects("feeding").map { it.toFeedingPlan() },
                litter = root.objects("litter").map { it.toLitterPlan() },
                consultations = root.objects("consultations").map { it.toConsultation() },
                vaccines = root.objects("vaccines").map { it.toVaccineDose() }
            )
        } catch (_: Exception) {
            LifeData()
        }
    }

    private fun JSONObject.objects(name: String): List<JSONObject> {
        val array = optJSONArray(name) ?: return emptyList()
        return List(array.length()) { array.getJSONObject(it) }
    }

    private inline fun <reified E : Enum<E>> JSONObject.enum(name: String, default: E): E =
        runCatching { enumValueOf<E>(optString(name)) }.getOrDefault(default)

    private fun Schedule.toJson() = JSONObject().apply {
        put("timesPerPeriod", timesPerPeriod)
        put("period", period.name)
        put("times", JSONArray().also { array -> times.forEach { array.put(it) } })
    }

    private fun JSONObject.toSchedule(): Schedule {
        val timesArray = optJSONArray("times")
        val count = optInt("timesPerPeriod", 1).coerceIn(1, ScheduleRules.MAX_TIMES)
        return Schedule(
            timesPerPeriod = count,
            period = enum("period", Period.DAY),
            times = List(count) { timesArray?.optString(it, "") ?: "" }
        )
    }

    private fun DoseProgress.toJson() = JSONObject().apply {
        put("key", key)
        put("done", JSONObject().also { obj -> done.forEach { (index, time) -> obj.put(index.toString(), time) } })
    }

    private fun JSONObject.toProgress(): DoseProgress {
        val doneObject = optJSONObject("done")
        val done = mutableMapOf<Int, String>()
        doneObject?.keys()?.forEach { key ->
            key.toIntOrNull()?.let { done[it] = doneObject.optString(key, "") }
        }
        return DoseProgress(key = optString("key", ""), done = done)
    }

    private fun FeedingPlan.toJson() = JSONObject().apply {
        put("id", id)
        put("petId", petId)
        put("foodType", foodType.name)
        put("schedule", schedule.toJson())
        put("progress", progress.toJson())
    }

    private fun JSONObject.toFeedingPlan() = FeedingPlan(
        id = optString("id", UUID.randomUUID().toString()),
        petId = optString("petId", ""),
        foodType = enum("foodType", FoodType.WET),
        schedule = optJSONObject("schedule")?.toSchedule() ?: Schedule(),
        progress = optJSONObject("progress")?.toProgress() ?: DoseProgress()
    )

    private fun LitterPlan.toJson() = JSONObject().apply {
        put("id", id)
        put("petId", petId)
        put("levelPercent", levelPercent)
        put("nextChange", nextChange)
        put("schedule", schedule.toJson())
        put("progress", progress.toJson())
    }

    private fun JSONObject.toLitterPlan() = LitterPlan(
        id = optString("id", UUID.randomUUID().toString()),
        petId = optString("petId", ""),
        levelPercent = optInt("levelPercent", 75).coerceIn(0, 100),
        nextChange = optString("nextChange", ""),
        schedule = optJSONObject("schedule")?.toSchedule() ?: Schedule(),
        progress = optJSONObject("progress")?.toProgress() ?: DoseProgress()
    )

    private fun Consultation.toJson() = JSONObject().apply {
        put("id", id)
        put("petId", petId)
        put("place", place)
        put("date", date)
        put("specialty", specialty)
    }

    private fun JSONObject.toConsultation() = Consultation(
        id = optString("id", UUID.randomUUID().toString()),
        petId = optString("petId", ""),
        place = optString("place", ""),
        date = optString("date", ""),
        specialty = optString("specialty", "")
    )

    private fun VaccineDose.toJson() = JSONObject().apply {
        put("id", id)
        put("petId", petId)
        put("vaccine", vaccine.name)
        put("doseType", doseType.name)
        put("status", status.name)
        put("place", place)
        put("date", date)
    }

    private fun JSONObject.toVaccineDose() = VaccineDose(
        id = optString("id", UUID.randomUUID().toString()),
        petId = optString("petId", ""),
        vaccine = enum("vaccine", VaccineType.RABIES),
        doseType = enum("doseType", VaccineDoseType.SINGLE),
        status = enum("status", DoseStatus.APPLIED),
        place = optString("place", ""),
        date = optString("date", "")
    )
}
