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
object LegacyPetPrefs {
    private const val PREFS_NAME = "catapp_pets_prefs"
    private const val KEY_PETS_JSON = "pets_json"

    fun load(context: Context): List<Pet> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PETS_JSON, null) ?: return emptyList()

        return try {
            val array = JSONArray(raw)
            List(array.length()) { index ->
                val obj = array.getJSONObject(index)
                Pet(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    name = obj.optString("name", ""),
                    sex = runCatching { PetSex.valueOf(obj.optString("sex")) }
                        .getOrDefault(PetSex.MALE),
                    ageValue = obj.optInt("ageValue", 1),
                    ageUnit = runCatching { AgeUnit.valueOf(obj.optString("ageUnit")) }
                        .getOrDefault(AgeUnit.YEARS),
                    breed = obj.optString("breed", ""),
                    photoUri = obj.optString("photoUri", ""),
                    avatarId = obj.optInt("avatarId", 0),
                    updatedAt = obj.optString("updatedAt", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
