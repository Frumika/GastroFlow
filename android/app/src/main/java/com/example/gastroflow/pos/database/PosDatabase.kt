package com.example.gastroflow.pos.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.gastroflow.pos.database.tables.DishRow
import com.example.gastroflow.pos.database.dao.MenuDao
import com.example.gastroflow.pos.database.tables.GuestRow
import com.example.gastroflow.pos.database.tables.LineRow
import com.example.gastroflow.pos.database.dao.OrderDao
import com.example.gastroflow.pos.database.tables.OrderDraftRow

@Database(
    entities = [DishRow::class, GuestRow::class, LineRow::class, OrderDraftRow::class],
    version = 3,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
    ],
)
abstract class PosDatabase : RoomDatabase() {
    abstract fun menu(): MenuDao
    abstract fun order(): OrderDao

    companion object {
        private var instance: PosDatabase? = null

        @Synchronized
        fun get(context: Context): PosDatabase =
            instance ?: Room.databaseBuilder(
                context.applicationContext, PosDatabase::class.java, "pos.db"
            ).build().also { instance = it }
    }
}
