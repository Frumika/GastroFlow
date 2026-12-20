package com.example.gastroflow.pos.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.gastroflow.pos.database.tables.DishRow
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seed(rows: List<DishRow>)

    @Query("SELECT * FROM dishes ORDER BY rowid")
    fun observe(): Flow<List<DishRow>>
}
