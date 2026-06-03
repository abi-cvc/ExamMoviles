package com.exam.moviles.repository

import com.exam.moviles.model.Item

interface DataRepository {
    val engineName: String
    suspend fun insert(item: Item): Result<Unit>
    suspend fun getAll(): Result<List<Item>>
    suspend fun deleteAll(): Result<Unit>
}
