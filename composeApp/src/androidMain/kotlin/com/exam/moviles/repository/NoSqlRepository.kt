package com.exam.moviles.repository

import android.content.Context
import com.exam.moviles.model.Item
import com.exam.moviles.util.Logger
import io.github.xxfast.kstore.KStore
import io.github.xxfast.kstore.file.storeOf
import kotlinx.io.files.Path

class NoSqlRepository(context: Context) : DataRepository {

    override val engineName = "NoSQL"
    private val tag = "NoSqlRepository"

    private val store: KStore<List<Item>> = storeOf(
        file = Path(context.filesDir.absolutePath + "/nosql_items.json"),
        default = emptyList()
    )

    override suspend fun insert(item: Item): Result<Unit> = runCatching {
        Logger.debug(tag, "INSERT '${item.name}'")
        store.update { current ->
            val list = current ?: emptyList()
            val newId = (list.maxOfOrNull { it.id } ?: 0L) + 1L
            list + item.copy(id = newId)
        }
        Logger.info(tag, "INSERT OK → '${item.name}'")
    }

    override suspend fun getAll(): Result<List<Item>> = runCatching {
        Logger.debug(tag, "GET ALL")
        (store.get() ?: emptyList())
            .also { Logger.info(tag, "GET OK — ${it.size} documento(s)") }
    }

    override suspend fun deleteAll(): Result<Unit> = runCatching {
        Logger.debug(tag, "DELETE ALL")
        store.set(emptyList())
        Logger.info(tag, "DELETE ALL OK")
    }
}
