package com.example.gastroflow.pos.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

internal object RegisterMigration : Migration(10, 11) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Сохраняем обе дочерние таблицы до DROP: у модификаторов ON DELETE CASCADE.
        db.execSQL("CREATE TEMP TABLE old_dishes AS SELECT * FROM dishes ORDER BY rowid")
        db.execSQL("CREATE TEMP TABLE old_modifier_groups AS SELECT * FROM modifier_groups ORDER BY rowid")
        db.execSQL("CREATE TEMP TABLE old_modifier_options AS SELECT * FROM modifier_options ORDER BY rowid")
        db.execSQL("DROP TABLE dishes")
        db.execSQL("CREATE TABLE dishes (id TEXT NOT NULL, name TEXT NOT NULL, price INTEGER NOT NULL, PRIMARY KEY(id))")
        db.execSQL("INSERT INTO dishes SELECT id, name, price FROM old_dishes ORDER BY rowid")
        db.execSQL("INSERT OR IGNORE INTO modifier_groups SELECT * FROM old_modifier_groups")
        db.execSQL("DROP TABLE old_modifier_groups")
        db.execSQL("INSERT OR IGNORE INTO modifier_options SELECT * FROM old_modifier_options")
        db.execSQL("DROP TABLE old_modifier_options")
        db.execSQL("CREATE TABLE categories (name TEXT NOT NULL, position INTEGER NOT NULL, PRIMARY KEY(name))")
        db.execSQL("""CREATE TABLE dish_categories (dishId TEXT NOT NULL,
            category TEXT NOT NULL,
            PRIMARY KEY(dishId, category),
            FOREIGN KEY(dishId) REFERENCES dishes(id) ON UPDATE NO ACTION ON DELETE CASCADE ,
            FOREIGN KEY(category) REFERENCES categories(name) ON UPDATE NO ACTION ON DELETE CASCADE )""")
        db.execSQL("CREATE INDEX index_dish_categories_category ON dish_categories (category)")
        db.execSQL("""CREATE TABLE employees (id INTEGER NOT NULL,
            name TEXT NOT NULL,
            surname TEXT NOT NULL,
            role TEXT NOT NULL,
            darkTheme INTEGER NOT NULL,
            PRIMARY KEY(id))""")
        db.execSQL("CREATE TABLE venues (id INTEGER NOT NULL, name TEXT NOT NULL, PRIMARY KEY(id))")
        db.execSQL("""CREATE TABLE registers (id INTEGER NOT NULL,
            venueId INTEGER NOT NULL,
            name TEXT NOT NULL,
            PRIMARY KEY(id),
            FOREIGN KEY(venueId) REFERENCES venues(id) )""")
        db.execSQL("CREATE INDEX index_registers_venueId ON registers (venueId)")
        db.execSQL("""CREATE TABLE dining_tables (number INTEGER NOT NULL,
            venueId INTEGER NOT NULL,
            PRIMARY KEY(number),
            FOREIGN KEY(venueId) REFERENCES venues(id) )""")
        db.execSQL("CREATE INDEX index_dining_tables_venueId ON dining_tables (venueId)")
        db.execSQL("""CREATE TABLE shifts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            registerId INTEGER NOT NULL,
            openedAt INTEGER NOT NULL,
            closedAt INTEGER,
            FOREIGN KEY(registerId) REFERENCES registers(id) )""")
        db.execSQL("CREATE INDEX index_shifts_registerId ON shifts (registerId)")
        db.execSQL("""CREATE TABLE shift_employees (shiftId INTEGER NOT NULL,
            employeeId INTEGER NOT NULL,
            PRIMARY KEY(shiftId, employeeId),
            FOREIGN KEY(shiftId) REFERENCES shifts(id) ,
            FOREIGN KEY(employeeId) REFERENCES employees(id) )""")
        db.execSQL("CREATE INDEX index_shift_employees_employeeId ON shift_employees (employeeId)")
        db.execSQL("""CREATE TABLE action_log (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            shiftId INTEGER NOT NULL,
            employeeId INTEGER NOT NULL,
            action TEXT NOT NULL,
            orderId INTEGER,
            createdAt INTEGER NOT NULL,
            FOREIGN KEY(shiftId, employeeId) REFERENCES shift_employees(shiftId, employeeId) )""")
        db.execSQL("CREATE INDEX index_action_log_shiftId_employeeId ON action_log (shiftId, employeeId)")
        db.execSQL("CREATE INDEX index_action_log_orderId ON action_log (orderId)")
        db.execSQL("ALTER TABLE orders ADD COLUMN employeeId INTEGER REFERENCES employees(id)")
        db.execSQL("ALTER TABLE orders ADD COLUMN shiftId INTEGER REFERENCES shifts(id)")
        db.execSQL("CREATE INDEX index_orders_employeeId ON orders (employeeId)")
        db.execSQL("CREATE INDEX index_orders_shiftId ON orders (shiftId)")
        db.execSQL("ALTER TABLE payments ADD COLUMN employeeId INTEGER REFERENCES employees(id)")
        db.execSQL("ALTER TABLE payments ADD COLUMN shiftId INTEGER REFERENCES shifts(id)")
        db.execSQL("CREATE INDEX index_payments_employeeId ON payments (employeeId)")
        db.execSQL("CREATE INDEX index_payments_shiftId ON payments (shiftId)")
        db.execSQL("INSERT INTO categories VALUES ('Хиты', 0), ('Все', 5)")
        db.execSQL("""INSERT OR IGNORE INTO categories SELECT DISTINCT category, CASE category
            WHEN 'Бургеры' THEN 1
            WHEN 'Закуски' THEN 2
            WHEN 'Напитки' THEN 3
            WHEN 'Десерты' THEN 4 ELSE 6 END FROM old_dishes""")
        db.execSQL("INSERT INTO dish_categories SELECT id, category FROM old_dishes")
        db.execSQL("INSERT OR IGNORE INTO dish_categories SELECT id, 'Все' FROM old_dishes")
        db.execSQL("INSERT OR IGNORE INTO dish_categories SELECT id, 'Хиты' FROM old_dishes WHERE hit = 1")
        db.execSQL("DROP TABLE old_dishes")
    }
}
