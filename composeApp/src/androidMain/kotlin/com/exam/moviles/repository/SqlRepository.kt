package com.exam.moviles.repository

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.exam.moviles.database.ExamDatabase
import com.exam.moviles.model.Item
import com.exam.moviles.util.Logger

class SqlRepository(context: Context) : DataRepository {

    override val engineName = "SQLite"
    private val tag = "SqlRepository"

    private val driver = AndroidSqliteDriver(ExamDatabase.Schema, context, "exam.db")
    private val queries = ExamDatabase(driver).itemsQueries

    override suspend fun insert(item: Item): Result<Unit> = runCatching {
        Logger.debug(tag, "INSERT '${item.name}'")
        queries.insertItem(item.name, item.description)
        Logger.info(tag, "INSERT OK → '${item.name}'")
    }

    override suspend fun getAll(): Result<List<Item>> = runCatching {
        Logger.debug(tag, "SELECT ALL")
        queries.selectAll().executeAsList()
            .map { row -> Item(id = row.id, name = row.name, description = row.description) }
            .also { Logger.info(tag, "SELECT OK — ${it.size} fila(s)") }
    }

    override suspend fun deleteAll(): Result<Unit> = runCatching {
        Logger.debug(tag, "DELETE ALL")
        queries.deleteAll()
        Logger.info(tag, "DELETE ALL OK")
    }
}
