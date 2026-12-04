package com.example.catapp.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Banco SQLite do CatApp (arquivo "catapp.db" na pasta privada do app).
 *
 * Tabelas: pets, feeding_plans, litter_plans, consultations e vaccine_doses. As tabelas de
 * "vida do pet" ligam-se ao pet pela coluna pet_id (com ON DELETE CASCADE).
 * Na primeira criação, se existirem dados antigos em SharedPreferences, eles são copiados para cá.
 */
class CatDatabase private constructor(private val appContext: Context) :
    SQLiteOpenHelper(appContext, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE pets (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                sex TEXT NOT NULL,
                age_value INTEGER NOT NULL,
                age_unit TEXT NOT NULL,
                breed TEXT NOT NULL,
                photo_uri TEXT NOT NULL DEFAULT '',
                avatar_id INTEGER NOT NULL DEFAULT 0,
                updated_at TEXT NOT NULL DEFAULT '',
                position INTEGER NOT NULL DEFAULT 0
            )"""
        )
        db.execSQL(
            """CREATE TABLE feeding_plans (
                id TEXT PRIMARY KEY,
                pet_id TEXT NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                food_type TEXT NOT NULL,
                times_per_period INTEGER NOT NULL,
                period TEXT NOT NULL,
                times TEXT NOT NULL DEFAULT '',
                progress_key TEXT NOT NULL DEFAULT '',
                progress_done TEXT NOT NULL DEFAULT '',
                position INTEGER NOT NULL DEFAULT 0
            )"""
        )
        db.execSQL(
            """CREATE TABLE litter_plans (
                id TEXT PRIMARY KEY,
                pet_id TEXT NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                level_percent INTEGER NOT NULL,
                next_change TEXT NOT NULL DEFAULT '',
                times_per_period INTEGER NOT NULL,
                period TEXT NOT NULL,
                times TEXT NOT NULL DEFAULT '',
                progress_key TEXT NOT NULL DEFAULT '',
                progress_done TEXT NOT NULL DEFAULT '',
                position INTEGER NOT NULL DEFAULT 0
            )"""
        )
        db.execSQL(
            """CREATE TABLE consultations (
                id TEXT PRIMARY KEY,
                pet_id TEXT NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                place TEXT NOT NULL,
                date TEXT NOT NULL,
                specialty TEXT NOT NULL DEFAULT '',
                position INTEGER NOT NULL DEFAULT 0
            )"""
        )
        db.execSQL(
            """CREATE TABLE vaccine_doses (
                id TEXT PRIMARY KEY,
                pet_id TEXT NOT NULL REFERENCES pets(id) ON DELETE CASCADE,
                vaccine TEXT NOT NULL,
                dose_type TEXT NOT NULL,
                status TEXT NOT NULL,
                place TEXT NOT NULL DEFAULT '',
                date TEXT NOT NULL,
                position INTEGER NOT NULL DEFAULT 0
            )"""
        )
        importLegacyPrefs(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Ainda só existe a versão 1 do banco.
    }

    // ---------- Pets ----------

    fun loadPets(): List<Pet> = readableDatabase.query(
        "pets", null, null, null, null, null, "position"
    ).use { c ->
        buildList {
            while (c.moveToNext()) {
                add(
                    Pet(
                        id = c.str("id"),
                        name = c.str("name"),
                        sex = runCatching { PetSex.valueOf(c.str("sex")) }.getOrDefault(PetSex.MALE),
                        ageValue = c.int("age_value"),
                        ageUnit = runCatching { AgeUnit.valueOf(c.str("age_unit")) }.getOrDefault(AgeUnit.YEARS),
                        breed = c.str("breed"),
                        photoUri = c.str("photo_uri"),
                        avatarId = c.int("avatar_id"),
                        updatedAt = c.str("updated_at")
                    )
                )
            }
        }
    }

    /** Grava a lista de pets (mesma ordem da lista). Pets que saíram da lista são apagados, com tudo o que era deles. */
    fun savePets(pets: List<Pet>) = writableDatabase.inTransaction { db -> writePets(db, pets) }

    private fun writePets(db: SQLiteDatabase, pets: List<Pet>) {
        val keep = pets.map { it.id }
        db.delete("pets", "id NOT IN (${keep.joinToString(",") { "?" }})", keep.toTypedArray())
        pets.forEachIndexed { index, pet ->
            val values = ContentValues().apply {
                put("name", pet.name.trim())
                put("sex", pet.sex.name)
                put("age_value", pet.ageValue)
                put("age_unit", pet.ageUnit.name)
                put("breed", pet.breed.trim())
                put("photo_uri", pet.photoUri)
                put("avatar_id", pet.avatarId)
                put("updated_at", pet.updatedAt)
                put("position", index)
            }
            // Atualiza o pet que já existe; só insere se for novo. (REPLACE apagaria, em cascata,
            // tudo o que já foi cadastrado para ele.)
            if (db.update("pets", values, "id = ?", arrayOf(pet.id)) == 0) {
                db.insert("pets", null, values.apply { put("id", pet.id) })
            }
        }
    }

    // ---------- Vida do pet ----------

    fun loadLife(): LifeData {
        val db = readableDatabase
        val feeding = db.query("feeding_plans", null, null, null, null, null, "position").use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        FeedingPlan(
                            id = c.str("id"),
                            petId = c.str("pet_id"),
                            foodType = runCatching { FoodType.valueOf(c.str("food_type")) }.getOrDefault(FoodType.WET),
                            schedule = c.schedule(),
                            progress = c.progress()
                        )
                    )
                }
            }
        }
        val litter = db.query("litter_plans", null, null, null, null, null, "position").use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        LitterPlan(
                            id = c.str("id"),
                            petId = c.str("pet_id"),
                            levelPercent = c.int("level_percent").coerceIn(0, 100),
                            nextChange = c.str("next_change"),
                            schedule = c.schedule(),
                            progress = c.progress()
                        )
                    )
                }
            }
        }
        val consultations = db.query("consultations", null, null, null, null, null, "position").use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        Consultation(
                            id = c.str("id"),
                            petId = c.str("pet_id"),
                            place = c.str("place"),
                            date = c.str("date"),
                            specialty = c.str("specialty")
                        )
                    )
                }
            }
        }
        val vaccines = db.query("vaccine_doses", null, null, null, null, null, "position").use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        VaccineDose(
                            id = c.str("id"),
                            petId = c.str("pet_id"),
                            vaccine = runCatching { VaccineType.valueOf(c.str("vaccine")) }.getOrDefault(VaccineType.RABIES),
                            doseType = runCatching { VaccineDoseType.valueOf(c.str("dose_type")) }
                                .getOrDefault(VaccineDoseType.SINGLE),
                            status = runCatching { DoseStatus.valueOf(c.str("status")) }.getOrDefault(DoseStatus.APPLIED),
                            place = c.str("place"),
                            date = c.str("date")
                        )
                    )
                }
            }
        }
        return LifeData(feeding = feeding, litter = litter, consultations = consultations, vaccines = vaccines)
    }

    /** Substitui tudo o que está salvo em "vida do pet" pelo conteúdo de [data]. */
    fun saveLife(data: LifeData) = writableDatabase.inTransaction { db -> writeLife(db, data) }

    private fun writeLife(db: SQLiteDatabase, data: LifeData) {
        listOf("feeding_plans", "litter_plans", "consultations", "vaccine_doses").forEach { db.delete(it, null, null) }
        data.feeding.forEachIndexed { index, p ->
            db.insert(
                "feeding_plans", null,
                ContentValues().apply {
                    put("id", p.id); put("pet_id", p.petId); put("food_type", p.foodType.name)
                    putSchedule(p.schedule); putProgress(p.progress); put("position", index)
                }
            )
        }
        data.litter.forEachIndexed { index, p ->
            db.insert(
                "litter_plans", null,
                ContentValues().apply {
                    put("id", p.id); put("pet_id", p.petId); put("level_percent", p.levelPercent)
                    put("next_change", p.nextChange)
                    putSchedule(p.schedule); putProgress(p.progress); put("position", index)
                }
            )
        }
        data.consultations.forEachIndexed { index, x ->
            db.insert(
                "consultations", null,
                ContentValues().apply {
                    put("id", x.id); put("pet_id", x.petId); put("place", x.place)
                    put("date", x.date); put("specialty", x.specialty); put("position", index)
                }
            )
        }
        data.vaccines.forEachIndexed { index, x ->
            db.insert(
                "vaccine_doses", null,
                ContentValues().apply {
                    put("id", x.id); put("pet_id", x.petId); put("vaccine", x.vaccine.name)
                    put("dose_type", x.doseType.name); put("status", x.status.name)
                    put("place", x.place); put("date", x.date); put("position", index)
                }
            )
        }
    }

    // ---------- Dados antigos (SharedPreferences) ----------

    private fun importLegacyPrefs(db: SQLiteDatabase) {
        val pets = LegacyPetPrefs.load(appContext)
        if (pets.isEmpty()) return
        val petIds = pets.map { it.id }.toSet()
        val life = LegacyLifePrefs.load(appContext)
        writePets(db, pets)
        // Registros de pets que não existem mais não entram (a chave estrangeira não deixaria).
        writeLife(
            db,
            LifeData(
                feeding = life.feeding.filter { it.petId in petIds },
                litter = life.litter.filter { it.petId in petIds },
                consultations = life.consultations.filter { it.petId in petIds },
                vaccines = life.vaccines.filter { it.petId in petIds }
            )
        )
    }

    companion object {
        private const val DB_NAME = "catapp.db"
        private const val DB_VERSION = 1

        @Volatile
        private var instance: CatDatabase? = null

        fun get(context: Context): CatDatabase =
            instance ?: synchronized(this) {
                instance ?: CatDatabase(context.applicationContext).also { instance = it }
            }
    }
}

private inline fun SQLiteDatabase.inTransaction(block: (SQLiteDatabase) -> Unit) {
    beginTransaction()
    try {
        block(this)
        setTransactionSuccessful()
    } finally {
        endTransaction()
    }
}

private fun Cursor.str(column: String): String = getString(getColumnIndexOrThrow(column)) ?: ""
private fun Cursor.int(column: String): Int = getInt(getColumnIndexOrThrow(column))

private fun ContentValues.putSchedule(schedule: Schedule) {
    put("times_per_period", schedule.timesPerPeriod)
    put("period", schedule.period.name)
    put("times", schedule.times.joinToString("|"))
}

private fun Cursor.schedule(): Schedule {
    val count = int("times_per_period").coerceIn(1, ScheduleRules.MAX_TIMES)
    val saved = str("times").split("|")
    return Schedule(
        timesPerPeriod = count,
        period = runCatching { Period.valueOf(str("period")) }.getOrDefault(Period.DAY),
        times = List(count) { saved.getOrElse(it) { "" } }
    )
}

/** As doses marcadas ficam como "0=08:00|1=18:00" (número da dose = horário). */
private fun ContentValues.putProgress(progress: DoseProgress) {
    put("progress_key", progress.key)
    put("progress_done", progress.done.entries.joinToString("|") { "${it.key}=${it.value}" })
}

private fun Cursor.progress(): DoseProgress {
    val done = mutableMapOf<Int, String>()
    str("progress_done").split("|").filter { it.isNotEmpty() }.forEach { part ->
        val index = part.substringBefore("=").toIntOrNull() ?: return@forEach
        done[index] = part.substringAfter("=", "")
    }
    return DoseProgress(key = str("progress_key"), done = done)
}
