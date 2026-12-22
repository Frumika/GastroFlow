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
    suspend fun seed(rows: List<DishRow>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGroups(rows: List<ModifierGroupRow>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOptions(rows: List<ModifierOptionRow>)

    @Transaction
    suspend fun seedMenu(dishes: List<DishRow>, groups: List<ModifierGroupRow>, options: List<ModifierOptionRow>) {
        seed(dishes)
        insertGroups(groups)
        insertOptions(options)
    }

    @Transaction
    @Query("SELECT * FROM dishes ORDER BY rowid")
    fun observe(): Flow<List<DishWithGroups>>
}
