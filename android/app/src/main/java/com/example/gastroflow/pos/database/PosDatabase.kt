package com.example.gastroflow.pos.database

import com.example.gastroflow.pos.database.tables.ModifierGroupRow
import com.example.gastroflow.pos.database.tables.ModifierOptionRow
import com.example.gastroflow.pos.database.tables.LineModifierRow
import android.content.Context
import com.example.gastroflow.pos.database.tables.GuestProfileRow
import com.example.gastroflow.pos.database.tables.GuestProfileLink
import androidx.room.AutoMigration
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.gastroflow.pos.database.tables.DishRow
import com.example.gastroflow.pos.database.dao.MenuDao
import com.example.gastroflow.pos.database.tables.GuestRow
import com.example.gastroflow.pos.database.tables.LineRow
import com.example.gastroflow.pos.database.dao.OrderDao
import com.example.gastroflow.pos.database.tables.OrderRow
import com.example.gastroflow.pos.database.tables.PaymentRow

@Database(
    entities = [DishRow::class, GuestRow::class, LineRow::class, OrderRow::class, PaymentRow::class,
        GuestProfileRow::class, GuestProfileLink::class, ModifierGroupRow::class, ModifierOptionRow::class, LineModifierRow::class],
    version = 10,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9),
        AutoMigration(from = 9, to = 10),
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
            ).addMigrations(MultipleOrders, PaymentStatuses, PartialPaymentAmount).build().also { instance = it }
    }
}

// Не пересоздаём guests: на неё ссылаются строки заказа с ON DELETE CASCADE.
internal object MultipleOrders : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE order_draft RENAME TO orders")
        db.execSQL("ALTER TABLE orders ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE orders ADD COLUMN employee TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE orders ADD COLUMN status TEXT NOT NULL DEFAULT 'Open'")
        db.execSQL("ALTER TABLE orders ADD COLUMN payment TEXT")
        db.execSQL("ALTER TABLE orders ADD COLUMN closedAt INTEGER")
        db.execSQL("ALTER TABLE guests ADD COLUMN orderId INTEGER NOT NULL DEFAULT 148")
        db.execSQL("ALTER TABLE guests ADD COLUMN label INTEGER NOT NULL DEFAULT 1")
        db.execSQL("CREATE INDEX index_guests_orderId ON guests(orderId)")
        db.execSQL("UPDATE guests SET label = number")
        db.execSQL("INSERT OR IGNORE INTO orders (id, tableNumber) SELECT 1, 5 WHERE EXISTS (SELECT 1 FROM guests)")
        db.execSQL("UPDATE orders SET id = 148, createdAt = strftime('%s','now') * 1000 WHERE id = 1")
        db.execSQL("DELETE FROM orders WHERE NOT EXISTS (SELECT 1 FROM guests)")
    }
}

internal object PaymentStatuses : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE orders ADD COLUMN paymentStatus TEXT NOT NULL DEFAULT 'Unpaid'")
        db.execSQL("UPDATE orders SET paymentStatus = 'Paid' WHERE payment IS NOT NULL")
    }
}

internal object PartialPaymentAmount : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE orders ADD COLUMN partialPaid INTEGER")
        // В версии 5 частичная оплата была только у демонстрационного заказа № 129.
        db.execSQL("UPDATE orders SET partialPaid = 24000 WHERE id = 129 AND paymentStatus = 'Partial'")
    }
}
