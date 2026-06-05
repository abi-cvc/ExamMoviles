package com.exam.moviles.repository

import android.content.Context
import com.exam.moviles.model.Item
import com.exam.moviles.model.ItemStorage
import com.exam.moviles.util.Logger
import kotlinx.serialization.json.Json

class NoSqlRepository(context: Context) : DataRepository {

    override val engineName = "NoSQL"
    private val tag = "NoSqlRepository"

    private val file = java.io.File(context.filesDir, "nosql_items.json")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun readStorage(): ItemStorage =
        try {
            if (file.exists()) json.decodeFromString(file.readText())
            else ItemStorage()
        } catch (e: Exception) {
            Logger.error(tag, "READ ERROR: ${e.message}")
            ItemStorage()
        }

    private fun writeStorage(storage: ItemStorage) =
        file.writeText(json.encodeToString(ItemStorage.serializer(), storage))

    override suspend fun insert(item: Item): Result<Unit> = runCatching {
        Logger.debug(tag, "INSERT '${item.name}'")
        val storage = readStorage()
        val newId = (storage.items.maxOfOrNull { it.id } ?: 0L) + 1L
        writeStorage(storage.copy(items = storage.items + item.copy(id = newId)))
        Logger.info(tag, "INSERT OK → '${item.name}'")
    }

    override suspend fun getAll(): Result<List<Item>> = runCatching {
        Logger.debug(tag, "GET ALL")
        readStorage().items.also { Logger.info(tag, "GET OK — ${it.size} documento(s)") }
    }

    override suspend fun deleteAll(): Result<Unit> = runCatching {
        Logger.debug(tag, "DELETE ALL")
        writeStorage(ItemStorage())
        Logger.info(tag, "DELETE ALL OK")
    }
}
