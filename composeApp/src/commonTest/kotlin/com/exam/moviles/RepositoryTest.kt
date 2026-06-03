package com.exam.moviles

import com.exam.moviles.model.Item
import com.exam.moviles.repository.DataRepository
import com.exam.moviles.viewmodel.MainViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// ---- Fake en memoria para tests sin Android ----
class FakeRepository(override val engineName: String) : DataRepository {
    private val store = mutableListOf<Item>()

    override suspend fun insert(item: Item): Result<Unit> {
        store.add(item.copy(id = store.size.toLong() + 1))
        return Result.success(Unit)
    }

    override suspend fun getAll(): Result<List<Item>> =
        Result.success(store.toList())

    override suspend fun deleteAll(): Result<Unit> {
        store.clear()
        return Result.success(Unit)
    }

    fun count() = store.size
}

// -----------------------------------------------

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoryTest {

    private val testScope = TestScope(UnconfinedTestDispatcher())

    /**
     * Prueba 1: insertar en SQL no afecta NoSQL.
     * Valida independencia total entre motores.
     */
    @Test
    fun insertar_en_SQL_no_aparece_en_NoSQL() = runTest {
        val fakeSql   = FakeRepository("SQLite")
        val fakeNoSql = FakeRepository("NoSQL")
        val vm = MainViewModel(fakeSql, fakeNoSql, testScope)

        // Motor activo por defecto → SQL
        assertEquals("SQLite", vm.uiState.value.activeEngine)

        vm.insertItem("Dato SQL", "descripción de prueba")

        assertEquals(1, fakeSql.count(),   "SQL debe tener 1 item")
        assertEquals(0, fakeNoSql.count(), "NoSQL no debe tener items")
    }

    /**
     * Prueba 2: conmutación cambia el motor activo y los datos visibles.
     * Valida que el switch actualiza el StateFlow y que la inserción
     * post-conmutación va al motor correcto.
     */
    @Test
    fun conmutacion_cambia_motor_y_datos_visibles() = runTest {
        val fakeSql   = FakeRepository("SQLite")
        val fakeNoSql = FakeRepository("NoSQL")
        val vm = MainViewModel(fakeSql, fakeNoSql, testScope)

        // Estado inicial → SQL
        assertTrue(vm.uiState.value.isUsingSql)

        // Conmutar a NoSQL
        vm.switchEngine(false)
        assertFalse(vm.uiState.value.isUsingSql)
        assertEquals("NoSQL", vm.uiState.value.activeEngine)

        // Insertar en NoSQL
        vm.insertItem("Dato NoSQL", "")
        assertEquals(0, fakeSql.count(),   "SQL sigue vacío")
        assertEquals(1, fakeNoSql.count(), "NoSQL tiene 1 item")

        // Volver a SQL y verificar que la lista cambia
        vm.switchEngine(true)
        assertEquals("SQLite", vm.uiState.value.activeEngine)
        assertEquals(0, vm.uiState.value.items.size, "SQL no tiene items")
    }
}
