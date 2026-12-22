package com.example.gastroflow.pos.database.dao

import androidx.room.*
import com.example.gastroflow.pos.database.tables.*
import kotlinx.coroutines.flow.Flow

data class GroupWithOptions(
    @Embedded val group: ModifierGroupRow,
    @Relation(parentColumn = "id", entityColumn = "groupId")
    val options: List<ModifierOptionRow>,
)

data class DishWithGroups(
    @Embedded val dish: DishRow,
    @Relation(parentColumn = "id", entityColumn = "dishId", entity = ModifierGroupRow::class)
    val groups: List<GroupWithOptions>,
)

@Dao
interface MenuDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seed(rows: List<DishRow>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGroups(rows: List<ModifierGroupRow>)

    @Upsert
    suspend fun upsertOptions(rows: List<ModifierOptionRow>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(rows: List<CategoryRow>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun link(rows: List<DishCategoryRow>)

    @Transaction
    suspend fun seedMenu(
        dishes: List<Pair<DishRow, String>>,
        groups: List<ModifierGroupRow>,
        options: List<ModifierOptionRow>,
    ) {
        val names = listOf("Хиты", "Бургеры", "Закуски", "Напитки", "Десерты", "Все", "Салаты")
        insertCategories(names.mapIndexed { index, name -> CategoryRow(name, index) })
        val inserted = seed(dishes.map { it.first })
        // При повторном запуске сохраняем изменённый состав категорий.
        link(dishes.flatMapIndexed { index, (dish, category) ->
            if (inserted[index] == -1L) emptyList()
            else listOf("Все", "Хиты", category).map { DishCategoryRow(dish.id, it) }
        })
        insertGroups(groups)
        upsertOptions(options)
    }

    @Query("SELECT name FROM categories ORDER BY position, name")
    fun categories(): Flow<List<String>>

    @Transaction
    @Query("""SELECT d.* FROM dishes d JOIN dish_categories c ON d.id = c.dishId
        WHERE c.category = :category ORDER BY d.rowid""")
    fun observe(category: String): Flow<List<DishWithGroups>>

    @Transaction
    @Query("SELECT * FROM dishes WHERE id = :id")
    suspend fun find(id: String): DishWithGroups?
}
